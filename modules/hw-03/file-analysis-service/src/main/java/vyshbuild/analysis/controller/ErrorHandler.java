package vyshbuild.analysis.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import vyshbuild.analysis.exception.NotFoundException;
import vyshbuild.analysis.exception.ServiceUnavailableException;
import vyshbuild.analysis.exception.ValidationException;
import vyshbuild.analysis.model.ErrorResponse;

// Turns exceptions into JSON errors
@RestControllerAdvice
public final class ErrorHandler {

    // Unknown report or submission
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse notFound(final NotFoundException exception) {
        return new ErrorResponse("Not found", exception.getMessage());
    }

    // Wrong request data
    @ExceptionHandler({
        ValidationException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badRequest(final Exception exception) {
        return new ErrorResponse("Bad request", exception.getMessage());
    }

    // File storing service can not be reached
    @ExceptionHandler(ServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse unavailable(final ServiceUnavailableException e) {
        return new ErrorResponse("Service unavailable", e.getMessage());
    }
}
