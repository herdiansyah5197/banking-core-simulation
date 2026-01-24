package id.banking.coresimulation.exception;

import java.io.Serial;

public class InsufficientBalanceException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1941770052730170450L;

    public InsufficientBalanceException(String message) {
        super(message);
    }
}
