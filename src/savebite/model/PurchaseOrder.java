package savebite.model;

import java.time.LocalDate;

/**
 * Order that the customer collects.
 */
@Developer(name = "Boran Efe", studentId = "22503026")
public class PurchaseOrder extends Order {

    private static final long serialVersionUID = 1L;

    private LocalDate pickupDate;

    PurchaseOrder(Customer customer, FoodListing listing) {
        super(customer, listing, OrderStatus.PENDING);
    }

    /**
     * Sets the status to COLLECTED.
     */
    @Override
    void complete() throws OrderAlreadyCompletedException {
        requireStatus(OrderStatus.PENDING);
        setStatus(OrderStatus.COLLECTED);
        pickupDate = LocalDate.now();
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }
}
