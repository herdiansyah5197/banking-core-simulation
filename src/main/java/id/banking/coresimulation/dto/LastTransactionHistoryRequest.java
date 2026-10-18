package id.banking.coresimulation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Data
public class LastTransactionHistoryRequest extends PagingBaseRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -3339375400419560538L;

    @Schema(description = "account number ", example = "1110000002")
    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Size(max = 50)
    private String accountNumber;


}
