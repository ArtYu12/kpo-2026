package vyshbuild.analysis.exception;

// Reports invalid request data
public class ValidationException extends RuntimeException {

    // Creates the exception
    public ValidationException(final String message) {
        super(message);
    }
}
