package id.banking.coresimulation;

import id.banking.coresimulation.dto.*;
import id.banking.coresimulation.exception.*;
import id.banking.coresimulation.repository.TransactionHistoryRepository;
import id.banking.coresimulation.service.TransactionService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
@ActiveProfiles("test")
class TransferIntegrationTest {
    @Autowired TransactionService service;
    @Autowired JdbcTemplate jdbc;
    @SpyBean TransactionHistoryRepository histories;

    @BeforeEach
    void resetData() {
        jdbc.update("DELETE FROM banking_simulation.transfer_receipt");
        jdbc.update("DELETE FROM banking_simulation.transaction_history");
        jdbc.update("DELETE FROM banking_simulation.customer_account");
        jdbc.update("DELETE FROM banking_simulation.customer_profile_detail");
        jdbc.update("""
                INSERT INTO banking_simulation.customer_profile_detail
                    (id, full_name, phone_number, cif, customer_status)
                VALUES (1, 'Customer One', '08001', 'CIF1', 'ACTIVE'),
                       (2, 'Customer Two', '08002', 'CIF2', 'ACTIVE')
                """);
        jdbc.update("""
                INSERT INTO banking_simulation.customer_account
                    (id, created_date, customer_id, account_number, account_status, balance, hold_balance, currency)
                VALUES (1, CURRENT_TIMESTAMP, 1, 'A', 1, 100, 0, 'IDR'),
                       (2, CURRENT_TIMESTAMP, 2, 'B', 1, 100, 0, 'IDR'),
                       (3, CURRENT_TIMESTAMP, 1, 'C', 1, 100, 0, 'IDR')
                """);
    }

    private TransferRequest request(String source, String destination, String amount, String key) {
        return TransferRequest.builder().sourceAccountNumber(source).destinationAccountNumber(destination)
                .destinationName("Receiver").amount(new BigDecimal(amount)).idempotencyKey(key).build();
    }

    private BigDecimal balance(String account) {
        return jdbc.queryForObject("SELECT balance FROM banking_simulation.customer_account WHERE account_number = ?",
                BigDecimal.class, account);
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM banking_simulation." + table, Integer.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-10", "0", "0.001", "100000000000000000"})
    void rejectsInvalidAmountsWithoutWrites(String amount) {
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", amount, "invalid")))
                .isInstanceOf(InvalidRequestException.class);
        assertThat(balance("A")).isEqualByComparingTo("100");
        assertThat(count("transaction_history")).isZero();
    }

    @Test
    void rejectsMissingKeySameAccountAndMissingAccount() {
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", "1", " ")))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> service.transferOnUs(request("A", "A", "1", "same")))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> service.transferOnUs(request("A", "missing", "1", "missing")))
                .isInstanceOf(DataNotFoundException.class);
        assertThat(count("transfer_receipt")).isZero();
    }

    @Test
    void checksActiveStatusCurrencyAndAvailableBalance() {
        jdbc.update("UPDATE banking_simulation.customer_account SET account_status=2 WHERE account_number='B'");
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", "1", "blocked")))
                .isInstanceOf(InvalidRequestException.class);
        jdbc.update("UPDATE banking_simulation.customer_account SET account_status=1, currency='USD' WHERE account_number='B'");
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", "1", "currency")))
                .isInstanceOf(InvalidRequestException.class);
        jdbc.update("UPDATE banking_simulation.customer_account SET currency='IDR' WHERE account_number='B'");
        jdbc.update("UPDATE banking_simulation.customer_account SET hold_balance=50 WHERE account_number='A'");
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", "60", "hold")))
                .isInstanceOf(InsufficientBalanceException.class);
        assertThat(balance("A")).isEqualByComparingTo("100");
    }

    @Test
    void commitsBalancesAndCorrelatedEntriesAndReplaysOriginalResult() {
        TransferRequest request = request("A", "B", "10", "retry");
        TransferResponse first = service.transferOnUs(request);
        service.transferOnUs(request("A", "B", "5", "second"));
        TransferResponse replay = service.transferOnUs(request);
        assertThat(replay).isEqualTo(first);
        assertThat(replay.getRemainingBalance()).isEqualByComparingTo("90");
        assertThat(balance("A")).isEqualByComparingTo("85");
        assertThat(balance("B")).isEqualByComparingTo("115");
        assertThat(count("transfer_receipt")).isEqualTo(2);
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM banking_simulation.transaction_history WHERE reference_no=?",
                Integer.class, first.getReferenceNo())).isEqualTo(2);
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", "11", "retry")))
                .isInstanceOf(IdempotencyConflictException.class);
        assertThat(balance("A")).isEqualByComparingTo("85");
    }

    @Test
    void sameCustomerSeesOnlyTheCorrectLedgerSidePerAccount() {
        service.transferOnUs(request("A", "C", "10", "own-accounts"));
        var source = service.lastHistoryTransactions(LastTransactionHistoryRequest.builder().accountNumber("A").build());
        var destination = service.lastHistoryTransactions(LastTransactionHistoryRequest.builder().accountNumber("C").build());
        assertThat(source.getData()).hasSize(1);
        assertThat(destination.getData()).hasSize(1);
        assertThat(source.getData().getFirst().getTrxType()).isEqualTo("DEBIT");
        assertThat(destination.getData().getFirst().getTrxType()).isEqualTo("CREDIT");
        assertThat(source.getData().getFirst().getReferenceNo())
                .isEqualTo(destination.getData().getFirst().getReferenceNo());
    }

    @Test
    void rollsBackBalancesWhenHistoryWriteFails() {
        doThrow(new IllegalStateException("simulated ledger failure")).when(histories).saveAll(any());
        assertThatThrownBy(() -> service.transferOnUs(request("A", "B", "10", "rollback")))
                .isInstanceOf(org.springframework.dao.InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalStateException.class);
        assertThat(balance("A")).isEqualByComparingTo("100");
        assertThat(balance("B")).isEqualByComparingTo("100");
        assertThat(count("transfer_receipt")).isZero();
        assertThat(count("transaction_history")).isZero();
    }

    private List<Object> concurrently(TransferRequest first, TransferRequest second) throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            List<Future<Object>> futures = new ArrayList<>();
            for (TransferRequest request : List.of(first, second)) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timeout");
                    try {
                        return service.transferOnUs(request);
                    } catch (RuntimeException e) {
                        return e;
                    }
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            return List.of(futures.get(0).get(15, TimeUnit.SECONDS), futures.get(1).get(15, TimeUnit.SECONDS));
        }
    }

    @Test
    void concurrentDebitsCannotOverspendOrLoseUpdates() throws Exception {
        List<Object> outcomes = concurrently(request("A", "B", "60", "one"), request("A", "C", "60", "two"));
        assertThat(outcomes.stream().filter(TransferResponse.class::isInstance)).hasSize(1);
        assertThat(outcomes.stream().filter(InsufficientBalanceException.class::isInstance)).hasSize(1);
        assertThat(balance("A")).isEqualByComparingTo("40");
        assertThat(balance("A").add(balance("B")).add(balance("C"))).isEqualByComparingTo("300");
        assertThat(count("transaction_history")).isEqualTo(2);
    }

    @Test
    void concurrentRetriesDebitOnlyOnce() throws Exception {
        List<Object> outcomes = concurrently(request("A", "B", "60", "same"), request("A", "B", "60", "same"));
        assertThat(outcomes).allMatch(TransferResponse.class::isInstance);
        assertThat(outcomes.get(0)).isEqualTo(outcomes.get(1));
        assertThat(balance("A")).isEqualByComparingTo("40");
        assertThat(count("transfer_receipt")).isEqualTo(1);
        assertThat(count("transaction_history")).isEqualTo(2);
    }

    @Test
    void oppositeDirectionTransfersCompleteWithoutDeadlock() throws Exception {
        List<Object> outcomes = concurrently(request("A", "B", "10", "out"), request("B", "A", "20", "back"));
        assertThat(outcomes).allMatch(TransferResponse.class::isInstance);
        assertThat(balance("A")).isEqualByComparingTo("110");
        assertThat(balance("B")).isEqualByComparingTo("90");
    }

    @Test
    void dateFilterIncludesLastEveningAndExcludesNextMidnight() {
        TransferResponse inside = service.transferOnUs(request("A", "C", "1", "inside"));
        TransferResponse outside = service.transferOnUs(request("A", "C", "1", "outside"));
        ZoneId zone = ZoneId.of("Asia/Jakarta");
        Instant evening = LocalDateTime.of(2026, 10, 18, 23, 59, 59).atZone(zone).toInstant();
        Instant nextMidnight = LocalDate.of(2026, 10, 19).atStartOfDay(zone).toInstant();
        jdbc.update("UPDATE banking_simulation.transaction_history SET trx_time=? WHERE reference_no=?",
                LocalDateTime.ofInstant(evening, ZoneOffset.UTC), inside.getReferenceNo());
        jdbc.update("UPDATE banking_simulation.transaction_history SET trx_time=? WHERE reference_no=?",
                LocalDateTime.ofInstant(nextMidnight, ZoneOffset.UTC), outside.getReferenceNo());
        for (String account : List.of("A", "C")) {
            var result = service.filterHistoryTransactions(TransactionHistoryFilterRequest.builder()
                    .accountNumber(account).startDate("2026-10-18").endDate("2026-10-18").build());
            assertThat(result.getData()).hasSize(1);
            assertThat(result.getData().getFirst().getReferenceNo()).isEqualTo(inside.getReferenceNo());
        }
    }

    @Test
    void rejectsInvalidCalendarRangeAndPaging() {
        var filter = TransactionHistoryFilterRequest.builder().accountNumber("A")
                .startDate("2026-02-30").endDate("2026-03-01").build();
        assertThatThrownBy(() -> service.filterHistoryTransactions(filter)).isInstanceOf(InvalidRequestException.class);
        filter.setStartDate("2026-03-02");
        assertThatThrownBy(() -> service.filterHistoryTransactions(filter)).isInstanceOf(InvalidRequestException.class);
        filter.setStartDate("2026-03-01");
        filter.setSize(101);
        assertThatThrownBy(() -> service.filterHistoryTransactions(filter)).isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void databaseRejectsDuplicateAccountsInvalidBalancesAndOrphanCustomers() {
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE banking_simulation.customer_account SET account_number='A' WHERE account_number='B'"))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE banking_simulation.customer_account SET balance=-1 WHERE account_number='A'"))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE banking_simulation.customer_account SET customer_id=999 WHERE account_number='A'"))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
