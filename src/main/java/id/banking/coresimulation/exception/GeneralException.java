package id.banking.coresimulation.exception;

import java.io.Serial;

public class GeneralException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 897065987142050936L;

    public GeneralException(String message) {
        super(message);
    }

}
