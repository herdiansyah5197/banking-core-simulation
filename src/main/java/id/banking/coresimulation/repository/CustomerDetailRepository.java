package id.banking.coresimulation.repository;

import id.banking.coresimulation.dto.DetailCustomerResponse;
import id.banking.coresimulation.entity.CustomerProfileDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerDetailRepository extends JpaRepository<CustomerProfileDetail, Long> {


    @Query("""
        select new id.banking.coresimulation.dto.DetailCustomerResponse(
            cd.name,
            cd.phoneNumber,
            cd.cif,
            cd.address
        )
        from CustomerProfileDetail cd
        where cd.cif = :cif
    """)
    Optional<DetailCustomerResponse> findCustomerAccountByCif(@Param("cif") String cif);


    @Query("""
    select ca.accountNumber
    from CustomerAccount ca
    join CustomerProfileDetail cd
        on cd.id = ca.customerId
    where cd.cif = :cif
    """)
    List<String> findAccounts(@Param("cif") String cif);



}
