package id.banking.coresimulation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransferResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = -5814255884865376449L;

    private BigDecimal amount;
    private BigDecimal remainingBalance;
    private String sourceAccountNumber;
    private boolean success;
    private String destinationAccountNumber;
    private String referenceNo;
}
