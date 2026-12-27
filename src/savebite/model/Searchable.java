package savebite.model;

/**
 * Interface for searchable classes.
 */
@Developer(name = "Can", studentId = "22503511")
public interface Searchable {

    /**
     * Checks if the object matches the keyword.
     *
     * @param keyword lower case keyword
     * @return true if this object contains the keyword
     */
    boolean matches(String keyword);
}
