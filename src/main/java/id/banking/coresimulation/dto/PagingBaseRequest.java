package id.banking.coresimulation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PagingBaseRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 4381756146869094991L;

    @Builder.Default
    @Min(0)
    private int page = 0;

    @Builder.Default
    @Min(1)
    @Max(100)
    private int size = 10;
}
