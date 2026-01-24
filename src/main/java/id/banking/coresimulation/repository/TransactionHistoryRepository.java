package id.banking.coresimulation.repository;

import id.banking.coresimulation.entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {

    @Query("""
    SELECT t FROM TransactionHistory t
    WHERE (t.accountNumber = :accountNumber OR t.destinationAccountNumber = :accountNumber)
      AND t.customerId = :customerId
      AND t.trxTime >= :fromDate
    ORDER BY t.trxTime DESC
    """)
    Page<TransactionHistory> findLast30DaysByAccount(
            @Param("accountNumber") String accountNumber,
            @Param("fromDate") Date fromDate,
            @Param("customerId") Long customerId,
            Pageable pageable
    );

    @Query("""
    SELECT t FROM TransactionHistory t
    WHERE (t.accountNumber = :accountNumber OR t.destinationAccountNumber = :accountNumber)
      AND t.customerId = :customerId
      AND t.trxTime BETWEEN :startDate AND :endDate
    ORDER BY t.trxTime DESC
""")
    Page<TransactionHistory> findByAccountAndDateRange(
            @Param("accountNumber") String accountNumber,
            @Param("customerId") Long customerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            Pageable pageable
    );


}
