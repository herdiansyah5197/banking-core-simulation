package id.banking.coresimulation.repository;

import id.banking.coresimulation.dto.BalanceCustomerResponse;
import id.banking.coresimulation.dto.DetailCustomerResponse;
import id.banking.coresimulation.entity.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {


    @Query("""
        select new id.banking.coresimulation.dto.BalanceCustomerResponse(
            ca.balance,
            ca.accountStatus,
            ca.accountNumber,
            ca.holdBalance,
            cp.name
        )
        from CustomerAccount ca join
            CustomerProfileDetail cp on
                cp.id = ca.customerId
        where ca.accountNumber = :accNum
   """)
    Optional<BalanceCustomerResponse> inquiryBalance(@Param("accNum") String accNum);

    Optional<CustomerAccount> findByAccountNumber(String accNum);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from CustomerAccount a where a.accountNumber = :accountNumber")
    Optional<CustomerAccount> findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);

}
