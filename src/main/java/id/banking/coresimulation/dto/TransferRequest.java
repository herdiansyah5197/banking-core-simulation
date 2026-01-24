package id.banking.coresimulation.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
public class TransferRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = -4006009316061031899L;

    @NonNull
    @Schema(description = "Nominal transfer", example = "500000.00")
    private BigDecimal amount;

    @NonNull
    @Schema(description = "Nomor akun pengirim", example = "1110000006")
    private String sourceAccountNumber;

    @NonNull
    @Schema(description = "Nomor akun penerima", example = "1110000003")
    private String destinationAccountNumber;

    @NonNull
    @Schema(description = "Nama pemilik akun penerima", example = "Eko Prasetyo")
    private String destinationName;

    @Schema(description = "description", example = "transfer")
    @Builder.Default
    private String description = "";

    @JsonIgnore
    private Long customerId;

    @JsonIgnore
    private Long customerIdDestination;
}
