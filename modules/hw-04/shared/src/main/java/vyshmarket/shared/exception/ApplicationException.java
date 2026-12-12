package vyshmarket.shared.exception;

import org.springframework.http.HttpStatus;

// Describes an expected API error
public final class ApplicationException extends RuntimeException {

    private final HttpStatus status;

    public ApplicationException(final HttpStatus status, final String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
