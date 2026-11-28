package vyshbuild.analysis.exception;

// Reports that a report or submission does not exist
public class NotFoundException extends RuntimeException {

    // Creates the exception
    public NotFoundException(final String message) {
        super(message);
    }
}
