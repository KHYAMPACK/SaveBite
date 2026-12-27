package savebite.model;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A food item listed by a business owner.
 */
@Developer(name = "Can", studentId = "22503511")
public class FoodListing implements Searchable, Comparable<FoodListing>, Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final double price;
    private int quantity;
    private final BusinessOwner owner;
    private final ArrayList<Order> orders = new ArrayList<>();

    FoodListing(String name, double price, int quantity, BusinessOwner owner) throws SaveBiteException {
        this.name = Check.notBlank(name, "food name");
        this.price = Check.positive(price, "price");
        this.quantity = Check.atLeast(quantity, 1, "quantity");
        this.owner = owner;
    }

    /**
     * Takes one from the quantity.
     *
     * @throws SaveBiteException if it is sold out
     */
    void takeOne() throws SaveBiteException {
        if (quantity <= 0) {
            throw new SaveBiteException("sold out");
        }
        quantity--;
    }

    /**
     * Adds one back to the quantity.
     */
    void giveBack() {
        quantity++;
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

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public BusinessOwner getOwner() {
        return owner;
    }

    @Override
    public boolean matches(String keyword) {
        return name.toLowerCase().contains(keyword)
                || owner.getBusinessName().toLowerCase().contains(keyword)
                || owner.getBusinessType().name().toLowerCase().contains(keyword);
    }

    /**
     * Compares by price.
     */
    @Override
    public int compareTo(FoodListing other) {
        return Double.compare(price, other.price);
    }

    @Override
    public String toString() {
        return name + " - " + String.format("%.2f TL", price) + " x" + quantity
                + " - " + owner.getBusinessName();
    }
}
