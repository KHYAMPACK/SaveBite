package savebite.model;

import java.time.LocalDate;

/**
 * A donated meal that a person in need can claim.
 */
@Developer(name = "Boran Efe", studentId = "22503026")
public class SuspendedMealDonation extends Order {

    private static final long serialVersionUID = 1L;

    private LocalDate claimDate;
    private PersonInNeed claimedBy;

    SuspendedMealDonation(Customer customer, FoodListing listing) {
        super(customer, listing, OrderStatus.AVAILABLE);
    }

    /**
     * Sets the status to CLAIMED.
     */
    @Override
    void complete() throws OrderAlreadyCompletedException {
        requireStatus(OrderStatus.AVAILABLE);
        setStatus(OrderStatus.CLAIMED);
        claimDate = LocalDate.now();
    }

    void setClaimedBy(PersonInNeed person) {
        this.claimedBy = person;
    }

    public PersonInNeed getClaimedBy() {
        return claimedBy;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }
}
