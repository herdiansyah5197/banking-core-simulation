package id.banking.coresimulation.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "transaction_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "destination_account_number")
    private String destinationAccountNumber;

    @Column(name = "destination_account_name")
    private String destinationAccountName;

    @Column(name = "trx_type")
    private String trxType; // DEBIT / CREDIT / TRANSFER

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "trx_status")
    private String trxStatus; // SUCCESS / FAILED

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "trx_time")
    private Date trxTime;

    @Column(name = "reference_no")
    private String referenceNo;

    @Column(name = "description")
    private String description;
}
