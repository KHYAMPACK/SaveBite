package savebite.model;

import java.io.Serializable;

/**
 * Abstract class for all users.
 */
@Developer(name = "Kaan", studentId = "22502467")
public abstract class User implements Searchable, Serializable {

    private static final long serialVersionUID = 1L;

    private static int nextUserId = 1;

    private final int userId;
    private final String name;
    private final String email;
    private final String password;

    /**
     * Creates a user.
     *
     * @param name the name
     * @param email the email
     * @param password the password
     * @throws SaveBiteException if a field is not valid
     */
    protected User(String name, String email, String password) throws SaveBiteException {
        this.name = Check.notBlank(name, "name");
        this.email = normalizeEmail(email);
        Check.notBlank(password, "password");
        if (password.length() < 4) {
            throw new SaveBiteException("password must be at least 4 characters");
        }
        this.password = password;
        this.userId = nextUserId++;
    }

    /**
     * Returns the email trimmed and in lower case.
     *
     * @param email the email
     * @return the clean email
     * @throws SaveBiteException if the email is null or has no @
     */
    public static String normalizeEmail(String email) throws SaveBiteException {
        if (email == null || !email.contains("@")) {
            throw new SaveBiteException("invalid email");
        }
        return email.trim().toLowerCase();
    }

    static void setNextUserId(int next) {
        nextUserId = next;
    }

    /**
     * Calculates the total money of the user.
     *
     * @return total spent for a customer, total earned for an owner
     */
    public abstract double calculateTotal();

    boolean checkPassword(String typed) {
        return password.equals(typed);
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean matches(String keyword) {
        return name.toLowerCase().contains(keyword) || email.contains(keyword);
    }

    /**
     * Users are equal if their emails are equal.
     */
    @Override
    public boolean equals(Object other) {
        if (other instanceof User) {
            User otherUser = (User) other;
            return this.email.equals(otherUser.email);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return email.hashCode();
    }
}
