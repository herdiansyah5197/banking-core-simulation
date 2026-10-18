package id.banking.coresimulation.repository;

import id.banking.coresimulation.entity.TransferReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TransferReceiptRepository extends JpaRepository<TransferReceipt, Long> {
    Optional<TransferReceipt> findBySourceAccountNumberAndIdempotencyKey(String sourceAccountNumber, String idempotencyKey);
}
