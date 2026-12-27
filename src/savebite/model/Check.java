package savebite.model;

/**
 * Helper methods for checking input.
 */
@Developer(name = "Kaan", studentId = "22502467")
public final class Check {

    private Check() {
    }

    /**
     * Checks that the text is not empty.
     */
    static String notBlank(String value, String field) throws SaveBiteException {
        if (value == null || value.trim().isEmpty()) {
            throw new SaveBiteException(field + " cant be empty");
        }
        return value.trim();
    }

    static double positive(double value, String field) throws SaveBiteException {
        if (value <= 0) {
            throw new SaveBiteException(field + " must be more than 0");
        }
        return value;
    }

    static int atLeast(int value, int min, String field) throws SaveBiteException {
        if (value < min) {
            throw new SaveBiteException(field + " must be at least " + min);
        }
        return value;
    }
}
