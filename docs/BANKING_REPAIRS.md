# Banking simulation

Java 21 / Spring Boot. Account, customer, and transaction services call core simulation through OpenFeign. Core owns PostgreSQL balances and transaction history.

## Run

From the parent banking workspace containing all four service repositories and the root compose.yaml:

```powershell
docker compose up --build
```

The transaction endpoint is `POST http://localhost:8084/api/transactionservice/v1/transaction/transfer-execute`.

```json
{
  "amount": 10000.00,
  "sourceAccountNumber": "1110000006",
  "destinationAccountNumber": "1110000003",
  "destinationName": "Citra Lestari",
  "description": "Transfer demo",
  "idempotencyKey": "7e944887-cc0f-42a7-af42-89f7ddfbd5ae"
}
```

## Transfer guarantees and API changes

- `idempotencyKey` is now required, with a maximum of 64 characters. Generate a new key for each new transfer. On timeout or an uncertain response, resend the same source, key, and payload.
- Keys are scoped to the source account. Successful retries return the original response, including its original remaining balance and `referenceNo`. A changed payload with the same key returns HTTP 409. Failed/rolled-back transfers do not consume a key.
- Amounts must be positive, fit NUMERIC(19,2), and have no more than two decimal places. Both accounts must be different, active, and use the same currency. Available balance excludes held funds.
- Core locks both account rows in account-number order before checking balances or an existing receipt. Balances, debit/credit history, and the retry receipt commit in one database transaction.
- Debit and credit share a reference number and timestamp. History selects DEBIT by source account and CREDIT by destination account, including transfers between accounts belonging to the same customer.
- Account balance inquiry always reads core. It no longer uses the Redis balance cache, avoiding both stale TTL results and an in-flight read repopulating stale cache after eviction. This adds a core/database read per inquiry. Existing balance cache keys are unused and expire naturally. Customer detail caching remains enabled; TTL properties ending in `seconds` now use seconds.
- History dates use strict `yyyy-MM-dd` values in `banking.business-zone` (default `Asia/Jakarta`). The end date includes the entire day, using an exclusive boundary at the next day's start. Page is zero-based and size must be 1–100.
- Hibernate binds timestamp values in UTC. Existing TIMESTAMP data should represent UTC; historical rows written using another timezone require a separately reviewed conversion.

## Errors

Responses contain `errorCode`, `sourceSystem`, and `message`.

| HTTP | Meaning |
| --- | --- |
| 400 | Invalid request, amount, dates, account status, or currency |
| 404 | Account not found |
| 409 | Idempotency mismatch, lock conflict, or database integrity conflict |
| 422 | Insufficient available balance |
| 500 | Unexpected core failure; internal exception details are not exposed |
| 502/503 | Upstream core failure/unavailability at transaction service |

Transaction service preserves structured core business errors for HTTP 400, 404, 409, and 422. On 409 `core-004`, correct the payload or use a new key for a genuinely new transfer. On lock conflicts or uncertain server/network failures, retry the original payload with the same key.

## Database migration

Flyway applies `V1_7__Transfer_integrity_and_idempotency.sql` on core startup. Existing migrations are unchanged. The new migration adds unique account/CIF constraints, customer foreign keys, balance checks, history indexes, and a transfer receipt table.

Existing duplicate identifiers, orphan customer references, null balances, negative balances, or holds exceeding balances will cause migration to fail. These require deliberate data correction; the migration does not delete or rewrite existing financial records.

Legacy history reference numbers are retained. Seed history in V1_6 uses account numbers different from the V1_5 account fixtures, so a history-to-account foreign key is deliberately not added; historical data reconciliation is outside this migration.

## Tests

Run from the parent banking workspace with Java 21 and Maven:

```powershell
mvn -f banking-core-simulation/pom.xml test
mvn -f banking-account-service/pom.xml test
mvn -f banking-customer-service/pom.xml test
mvn -f banking-transaction-service/pom.xml test
```

Core tests use an isolated H2 database in PostgreSQL compatibility mode and execute the actual Flyway migrations. They cover invalid transfers, held funds, rollback, simultaneous debits, concurrent idempotent retries, opposite-direction transfers, history ownership, date boundaries, and database constraints. HTTP tests check validation and error propagation. Account tests verify that repeated inquiries read updated balances; customer tests verify cache TTL units.

H2 tests do not replace an integration run against PostgreSQL. Validate the migration and concurrency behavior against PostgreSQL before deploying to a shared environment.
