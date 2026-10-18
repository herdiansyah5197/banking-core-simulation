package id.banking.coresimulation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.*;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -4006009316061031899L;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Digits(integer = 17, fraction = 2)
    @Schema(description = "Nominal transfer", example = "500000.00")
    private BigDecimal amount;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "Nomor akun pengirim", example = "1110000006")
    private String sourceAccountNumber;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "Nomor akun penerima", example = "1110000003")
    private String destinationAccountNumber;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Nama pemilik akun penerima", example = "Eko Prasetyo")
    private String destinationName;

    @Schema(description = "description", example = "transfer")
    @Builder.Default
    @Size(max = 255)
    private String description = "";

    @NotBlank
    @Size(max = 64)
    @Schema(description = "Unique key per source account. Reuse the same key and payload when retrying a transfer.",
            example = "7e944887-cc0f-42a7-af42-89f7ddfbd5ae")
    private String idempotencyKey;

    @JsonIgnore
    private Long customerId;

    @JsonIgnore
    private Long customerIdDestination;
}
