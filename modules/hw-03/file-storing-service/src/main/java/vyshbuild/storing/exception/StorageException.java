package vyshbuild.storing.exception;

// Reports that a file could not be written or read
public class StorageException extends RuntimeException {

    // Creates the exception
    public StorageException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
