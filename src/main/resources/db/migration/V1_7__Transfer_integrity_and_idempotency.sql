-- Do not silently repair duplicate accounts or invalid balances: existing data must satisfy these constraints.
ALTER TABLE customer_profile_detail ADD CONSTRAINT uq_customer_cif UNIQUE (cif);
ALTER TABLE customer_account ADD CONSTRAINT uq_customer_account_number UNIQUE (account_number);
ALTER TABLE customer_account ADD CONSTRAINT fk_account_customer
    FOREIGN KEY (customer_id) REFERENCES customer_profile_detail (id);
ALTER TABLE customer_account ALTER COLUMN balance SET NOT NULL;
ALTER TABLE customer_account ALTER COLUMN hold_balance SET NOT NULL;
ALTER TABLE customer_account ALTER COLUMN currency SET NOT NULL;
ALTER TABLE customer_account ALTER COLUMN account_status SET NOT NULL;
ALTER TABLE customer_account ADD CONSTRAINT ck_account_balance CHECK (balance >= 0);
ALTER TABLE customer_account ADD CONSTRAINT ck_account_hold CHECK (hold_balance >= 0 AND hold_balance <= balance);
ALTER TABLE customer_account ADD CONSTRAINT ck_account_currency CHECK (TRIM(currency) <> '');

ALTER TABLE transaction_history ALTER COLUMN account_number TYPE VARCHAR(50);
ALTER TABLE transaction_history ALTER COLUMN destination_account_number TYPE VARCHAR(50);
ALTER TABLE transaction_history ADD CONSTRAINT fk_history_customer
    FOREIGN KEY (customer_id) REFERENCES customer_profile_detail (id);
ALTER TABLE transaction_history ADD CONSTRAINT ck_history_amount CHECK (amount > 0);

CREATE INDEX ix_history_source_time ON transaction_history (account_number, customer_id, trx_type, trx_time, id);
CREATE INDEX ix_history_destination_time ON transaction_history (destination_account_number, customer_id, trx_type, trx_time, id);
CREATE INDEX ix_history_reference ON transaction_history (reference_no);
CREATE INDEX ix_account_customer ON customer_account (customer_id);

CREATE TABLE transfer_receipt (
    id BIGSERIAL PRIMARY KEY,
    source_account_number VARCHAR(50) NOT NULL REFERENCES customer_account (account_number),
    idempotency_key VARCHAR(64) NOT NULL,
    destination_account_number VARCHAR(50) NOT NULL REFERENCES customer_account (account_number),
    destination_name VARCHAR(100) NOT NULL,
    amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    remaining_balance NUMERIC(19,2) NOT NULL CHECK (remaining_balance >= 0),
    reference_no VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    CONSTRAINT uq_transfer_receipt_source_key UNIQUE (source_account_number, idempotency_key),
    CONSTRAINT ck_transfer_different_accounts CHECK (source_account_number <> destination_account_number)
);
