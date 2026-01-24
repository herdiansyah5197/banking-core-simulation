package id.banking.coresimulation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "customer_account")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "created_date")
    private Date createDate;

    @Column(length = 50, name = "created_by")
    private String createdBy;

    @Column(name = "modified_date")
    private Date modifiedDate;

    @Column(length = 50, name = "modified_by")
    private String modifiedBy;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "account_status")
    private Integer accountStatus;

    @Column(name = "balance")
    private BigDecimal balance;

    @Column(name = "hold_balance")
    private BigDecimal holdBalance;

    @Column(name = "currency")
    private String currency;

}

