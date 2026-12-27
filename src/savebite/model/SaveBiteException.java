package savebite.model;

/**
 * Exception for SaveBite errors.
 */
@Developer(name = "Mert", studentId = "22503239")
public class SaveBiteException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the error message
     */
    public SaveBiteException(String message) {
        super(message);
    }

    /**
     * @param message the error message
     * @param cause the original exception
     */
    public SaveBiteException(String message, Throwable cause) {
        super(message, cause);
    }
}
