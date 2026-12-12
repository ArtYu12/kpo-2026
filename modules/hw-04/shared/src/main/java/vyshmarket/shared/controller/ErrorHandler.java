package vyshmarket.shared.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vyshmarket.shared.exception.ApplicationException;
import vyshmarket.shared.model.ErrorResponse;

// Converts application errors to HTTP responses
@RestControllerAdvice
public final class ErrorHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handle(
            final ApplicationException exception
    ) {
        return ResponseEntity.status(exception.getStatus())
                .body(new ErrorResponse(exception.getMessage()));
    }
}
