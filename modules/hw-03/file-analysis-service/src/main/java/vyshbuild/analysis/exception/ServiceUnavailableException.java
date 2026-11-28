package vyshbuild.analysis.exception;

// Reports that another service can not be reached
public class ServiceUnavailableException extends RuntimeException {

    // Creates the exception
    public ServiceUnavailableException(final String message) {
        super(message);
    }
}
