package savebite.model;

/**
 * Student user. Gets a discount.
 */
@Developer(name = "Kaan", studentId = "22502467")
public class Student extends Customer {

    private static final long serialVersionUID = 1L;

    public static final double STUDENT_DISCOUNT_RATE = 0.20;

    private final String studentId;

    Student(String name, String email, String password, String studentId) throws SaveBiteException {
        super(name, email, password);
        this.studentId = Check.notBlank(studentId, "student id");
        if (!this.studentId.matches("\\d+")) {
            throw new SaveBiteException("student id must be only digits");
        }
    }

    /**
     * Price with the student discount.
     */
    @Override
    public double calculatePrice(FoodListing listing) {
        return listing.getPrice() * (1 - STUDENT_DISCOUNT_RATE);
    }

    public String getStudentId() {
        return studentId;
    }
}
