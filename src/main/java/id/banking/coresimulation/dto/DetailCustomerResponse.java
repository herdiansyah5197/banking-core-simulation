package id.banking.coresimulation.dto;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
public class DetailCustomerResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1454735030129081545L;

    private String fullName;
    private String phoneNumber;
    private String cif;
    private String[] accountNumbers;
    private String address;

    public DetailCustomerResponse(
            String fullName,
            String phoneNumber,
            String cif,
            String address
    ) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.cif = cif;
        this.address = address;
    }
}
