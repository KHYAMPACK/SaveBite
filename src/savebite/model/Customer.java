package savebite.model;

import java.util.ArrayList;

/**
 * Customer user. Can buy and donate meals.
 */
@Developer(name = "Kaan", studentId = "22502467")
public class Customer extends User {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Order> orders = new ArrayList<>();

    Customer(String name, String email, String password) throws SaveBiteException {
        super(name, email, password);
    }

    /**
     * Calculates the price for this customer.
     *
     * @param listing the listing
     * @return the price
     */
    public double calculatePrice(FoodListing listing) {
        return listing.getPrice();
    }

    /**
     * Total of all orders of this customer.
     */
    @Override
    public double calculateTotal() {
        double total = 0;
        for (Order order : orders) {
            total += order.getAmount();
        }
        return total;
    }

    ArrayList<Order> getOrders() {
        return orders;
    }

    void addOrder(Order order) {
        orders.add(order);
    }

    void removeOrder(Order order) {
        orders.remove(order);
    }

    @Override
    public String toString() {
        return "#" + getUserId() + " " + getName() + " (" + getEmail() + ") - " + orders.size() + " orders";
    }
}
