package id.banking.coresimulation.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/** Committed with the balances and ledger entries, so retries return the original result. */
@Entity
@Table(name = "transfer_receipt", uniqueConstraints = @UniqueConstraint(
        name = "uq_transfer_receipt_source_key", columnNames = {"source_account_number", "idempotency_key"}))
@Getter
@Setter
@NoArgsConstructor
public class TransferReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "source_account_number", nullable = false, length = 50)
    private String sourceAccountNumber;
    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;
    @Column(name = "destination_account_number", nullable = false, length = 50)
    private String destinationAccountNumber;
    @Column(name = "destination_name", nullable = false, length = 100)
    private String destinationName;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(name = "remaining_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal remainingBalance;
    @Column(name = "reference_no", nullable = false, unique = true, length = 50)
    private String referenceNo;
    @Column(nullable = false, length = 255)
    private String description;
}
