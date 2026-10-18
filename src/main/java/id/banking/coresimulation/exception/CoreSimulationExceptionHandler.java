package id.banking.coresimulation.exception;

import id.banking.coresimulation.dto.ErrorDtoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Slf4j
public class CoreSimulationExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<Object> notFound(DataNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, "core-001", e.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<Object> invalid(InvalidRequestException e) {
        return error(HttpStatus.BAD_REQUEST, "core-002", e.getMessage());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<Object> insufficient(InsufficientBalanceException e) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "core-003", e.getMessage());
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<Object> idempotency(IdempotencyConflictException e) {
        return error(HttpStatus.CONFLICT, "core-004", e.getMessage());
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<Object> lockConflict(PessimisticLockingFailureException e) {
        return error(HttpStatus.CONFLICT, "core-005", "Transfer is busy; retry with the same idempotency key");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> integrity(DataIntegrityViolationException e) {
        log.error("Database integrity violation", e);
        return error(HttpStatus.CONFLICT, "core-006", "Request conflicts with stored data");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getField() + ": " + field.getDefaultMessage())
                .sorted().distinct().collect(java.util.stream.Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, "core-002", message);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return error(HttpStatus.BAD_REQUEST, "core-002", "Malformed JSON request");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception e) {
        log.error("Unexpected core error", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "0019", "Internal server error");
    }

    private ResponseEntity<Object> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ErrorDtoResponse.builder()
                .sourceSystem("core-simulation").errorCode(code).message(message).build());
    }
}
