package id.banking.coresimulation.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
public class ErrorDtoResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = -7330581525194471134L;

    private String errorCode;
    private String sourceSystem;
    private String message;
}
