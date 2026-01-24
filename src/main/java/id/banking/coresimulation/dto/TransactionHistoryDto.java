package id.banking.coresimulation.dto;

import id.banking.coresimulation.constant.TransactionType;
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
public class TransactionHistoryDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -3339375400419560538L;

    private BigDecimal amount;
    private String trxType;
    private String srcAccount;
    private String destAccount;
    private String trxStatus;
    private String description;
    private String referenceNo;
    private String dateTrx;
}
