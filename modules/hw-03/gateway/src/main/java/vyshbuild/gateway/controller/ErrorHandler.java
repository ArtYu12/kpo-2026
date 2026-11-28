package vyshbuild.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import vyshbuild.gateway.exception.DownstreamException;
import vyshbuild.gateway.exception.ServiceUnavailableException;
import vyshbuild.gateway.model.ErrorResponse;

// Turns exceptions into JSON errors, so the client always gets a message
@RestControllerAdvice
public final class ErrorHandler {

    // One of the services can not be reached
    @ExceptionHandler(ServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse unavailable(final ServiceUnavailableException e) {
        return new ErrorResponse("Service unavailable", e.getMessage());
    }

    // A service answered with an error, pass it to the client
    @ExceptionHandler(DownstreamException.class)
    public ResponseEntity<ErrorResponse> downstream(
            final DownstreamException exception
    ) {
        HttpStatus status = HttpStatus.resolve(exception.status());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        return ResponseEntity.status(status).body(new ErrorResponse(
                status.getReasonPhrase(),
                exception.getMessage()
        ));
    }

    // Text instead of a number in the path
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse wrongType(
            final MethodArgumentTypeMismatchException exception
    ) {
        return new ErrorResponse(
                "Bad Request",
                "Wrong value of " + exception.getName()
        );
    }

    // Wrong request data
    @ExceptionHandler({
        MissingServletRequestParameterException.class,
        MissingServletRequestPartException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badRequest(final Exception exception) {
        return new ErrorResponse("Bad Request", exception.getMessage());
    }

    // File is bigger than the limit
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
    public ErrorResponse tooLarge(final MaxUploadSizeExceededException e) {
        return new ErrorResponse("Too large", "File is larger than 20 MB");
    }
}
