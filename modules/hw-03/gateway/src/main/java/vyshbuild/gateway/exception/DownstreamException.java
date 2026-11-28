package vyshbuild.gateway.exception;

// Error answer of a service that has to be passed to the client
public final class DownstreamException extends RuntimeException {

    private final int status;

    // Creates the exception
    public DownstreamException(final int status, final String message) {
        super(message);
        this.status = status;
    }

    // Returns the HTTP status of the service answer
    public int status() {
        return status;
    }
}
