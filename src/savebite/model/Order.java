package savebite.model;

import java.io.Serializable;

/**
 * Abstract class for orders.
 */
@Developer(name = "Boran Efe", studentId = "22503026")
public abstract class Order implements Searchable, Serializable {

    private static final long serialVersionUID = 1L;

    private static int nextOrderId = 1;

    private final int orderId;
    private final Customer customer;
    private final FoodListing listing;
    private final double amount;
    private OrderStatus status;

    /**
     * Creates an order.
     *
     * @param customer the customer
     * @param listing the listing
     * @param status the first status
     */
    protected Order(Customer customer, FoodListing listing, OrderStatus status) {
        this.orderId = nextOrderId++;
        this.customer = customer;
        this.listing = listing;
        this.amount = customer.calculatePrice(listing);
        this.status = status;
    }

    static void setNextOrderId(int next) {
        nextOrderId = next;
    }

    /**
     * Completes the order (collected or claimed).
     */
    abstract void complete() throws OrderAlreadyCompletedException;

    /**
     * Checks the status of the order.
     *
     * @param expected the status it should have
     * @throws OrderAlreadyCompletedException if the status is different
     */
    protected void requireStatus(OrderStatus expected) throws OrderAlreadyCompletedException {
        if (status != expected) {
            if (expected == OrderStatus.AVAILABLE) {
                throw new OrderAlreadyCompletedException("this meal was already claimed");
            }
            throw new OrderAlreadyCompletedException("this order was already completed");
        }
    }

    /**
     * Changes the status.
     *
     * @param status the new status
     */
    protected void setStatus(OrderStatus status) {
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public FoodListing getListing() {
        return listing;
    }

    public double getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    @Override
    public boolean matches(String keyword) {
        return String.valueOf(orderId).contains(keyword)
                || customer.getName().toLowerCase().contains(keyword)
                || listing.getName().toLowerCase().contains(keyword)
                || status.name().toLowerCase().contains(keyword);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Order)) {
            return false;
        }
        return orderId == ((Order) other).orderId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(orderId);
    }

    @Override
    public String toString() {
        return "#" + orderId + " " + customer.getName() + " - " + listing.getName() + " - "
                + String.format("%.2f TL", amount) + " - " + status;
    }
}
