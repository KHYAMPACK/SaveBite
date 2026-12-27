package savebite.model;

/**
 * Thrown when an order is already collected or claimed.
 */
@Developer(name = "Boran Efe", studentId = "22503026")
public class OrderAlreadyCompletedException extends SaveBiteException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message the error message
     */
    public OrderAlreadyCompletedException(String message) {
        super(message);
    }
}
