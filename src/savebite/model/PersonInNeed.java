package savebite.model;

/**
 * Person in need. Can claim donated meals.
 */
@Developer(name = "Kaan", studentId = "22502467")
public class PersonInNeed extends Customer {

    private static final long serialVersionUID = 1L;

    PersonInNeed(String name, String email, String password) throws SaveBiteException {
        super(name, email, password);
    }

    /**
     * Claims a donated meal.
     *
     * @param donation the donation
     * @throws OrderAlreadyCompletedException if it was already claimed
     */
    void claimSuspendedMeal(SuspendedMealDonation donation) throws OrderAlreadyCompletedException {
        donation.complete();
        donation.setClaimedBy(this);
    }
}
