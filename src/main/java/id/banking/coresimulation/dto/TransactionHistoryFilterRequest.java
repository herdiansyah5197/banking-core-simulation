package id.banking.coresimulation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Data
public class TransactionHistoryFilterRequest extends PagingBaseRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -3339375400419560538L;


    @Schema(description = "start date max 30 day", example = "2025-12-01")
    @Builder.Default
    private String startDate = "";

    @Schema(description = "end date max 30 days", example = "2026-01-01")
    @Builder.Default
    private String endDate = "";

    @Schema(description = "account number ", example = "1110000002")
    @NotBlank
    @Size(max = 50)
    private String accountNumber;


}
