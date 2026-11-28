package vyshbuild.gateway.exception;

// Reports that a service can not be reached
public class ServiceUnavailableException extends RuntimeException {

    // Creates the exception
    public ServiceUnavailableException(final String message) {
        super(message);
    }
}
