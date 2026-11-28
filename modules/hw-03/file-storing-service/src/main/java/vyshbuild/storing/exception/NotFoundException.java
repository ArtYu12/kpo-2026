package vyshbuild.storing.exception;

// Reports that a submission does not exist
public class NotFoundException extends RuntimeException {

    // Creates the exception
    public NotFoundException(final String message) {
        super(message);
    }
}
