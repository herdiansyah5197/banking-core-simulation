package id.banking.coresimulation.exception;

import java.io.Serial;

public class DataNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = -8106367166194237976L;

    public DataNotFoundException(String message) {
        super(message);
    }

}
