package id.banking.coresimulation.exception;

import id.banking.coresimulation.dto.ErrorDtoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;


@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
@Slf4j
public class CoreSimulationExceptionHandler extends ResponseEntityExceptionHandler {

    final String DATA_NOT_FOUND = "core-001";
    final String SERVER_ERROR = "0019";

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<Object> handleDataNotFoundException(DataNotFoundException e) {
        log.info("Handling DataNotFoundException");

        ErrorDtoResponse errorDetail = ErrorDtoResponse.builder()
                .message(e.getMessage())
                .errorCode(DATA_NOT_FOUND).build();
        return new ResponseEntity<>(errorDetail, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(GeneralException.class)
    public ResponseEntity<Object> errorServer(DataNotFoundException e) {
        log.info("Handling generalException");

        ErrorDtoResponse errorDetail = ErrorDtoResponse.builder()
                .message(e.getMessage())
                .errorCode(SERVER_ERROR).build();
        return new ResponseEntity<>(errorDetail, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
