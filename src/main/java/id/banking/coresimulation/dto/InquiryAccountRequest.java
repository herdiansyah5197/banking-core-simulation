package id.banking.coresimulation.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
public class InquiryAccountRequest implements Serializable {


    @Serial
    private static final long serialVersionUID = -7166684376540952862L;

    private String accNum;
    private String cif;
    private Long customerId;
}
