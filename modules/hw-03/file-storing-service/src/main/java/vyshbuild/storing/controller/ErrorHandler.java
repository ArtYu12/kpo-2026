package vyshbuild.storing.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import vyshbuild.storing.exception.NotFoundException;
import vyshbuild.storing.exception.StorageException;
import vyshbuild.storing.exception.ValidationException;
import vyshbuild.storing.model.ErrorResponse;

// Turns exceptions into JSON errors
@RestControllerAdvice
public final class ErrorHandler {

    // Unknown submission
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse notFound(final NotFoundException exception) {
        return new ErrorResponse("Not found", exception.getMessage());
    }

    // Wrong request data
    @ExceptionHandler({
        ValidationException.class,
        MissingServletRequestParameterException.class,
        MissingServletRequestPartException.class,
        MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badRequest(final Exception exception) {
        return new ErrorResponse("Bad request", exception.getMessage());
    }

    // File is bigger than the limit
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
    public ErrorResponse tooLarge(final MaxUploadSizeExceededException e) {
        return new ErrorResponse("Too large", "File is too large");
    }

    // Problem with the disk
    @ExceptionHandler(StorageException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse storage(final StorageException exception) {
        return new ErrorResponse("Storage error", exception.getMessage());
    }
}
