package savebite.model;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

/**
 * The system class. Keeps the users and orders.
 */
@Developer(name = "Mert, Kaan, Can, Boran Efe", studentId = "22503239, 22502467, 22503511, 22503026")
public class SaveBiteSystem {

    private static final String DATA_FILE = "savebite.dat";
    private static final String SETTINGS_FILE = "settings.dat";

    private final ArrayList<Order> orders = new ArrayList<>();
    private final HashSet<User> users = new HashSet<>();
    private final HashMap<String, User> usersByEmail = new HashMap<>();
    private final ArrayList<SaveBiteListener> listeners = new ArrayList<>();

    // users

    /**
     * Registers a new customer.
     *
     * @param name the name
     * @param email the email
     * @param password the password
     * @return the new customer
     * @throws SaveBiteException if the email is already registered
     */
    public Customer registerCustomer(String name, String email, String password) throws SaveBiteException {
        Customer customer = new Customer(name, email, password);
        addUser(customer);
        return customer;
    }

    /**
     * Registers a new student.
     *
     * @param name the name
     * @param email the email
     * @param password the password
     * @param studentId the student id
     * @return the new student
     * @throws SaveBiteException if the email is already registered
     */
    public Student registerStudent(String name, String email, String password, String studentId)
            throws SaveBiteException {
        Student student = new Student(name, email, password, studentId);
        addUser(student);
        return student;
    }

    /**
     * Registers a new person in need.
     *
     * @param name the name
     * @param email the email
     * @param password the password
     * @return the new person in need
     * @throws SaveBiteException if the email is already registered
     */
    public PersonInNeed registerPersonInNeed(String name, String email, String password) throws SaveBiteException {
        PersonInNeed person = new PersonInNeed(name, email, password);
        addUser(person);
        return person;
    }

    /**
     * Registers a new business owner.
     *
     * @param name the name
     * @param email the email
     * @param password the password
     * @param businessName name of the business
     * @param type type of the business
     * @return the new owner
     * @throws SaveBiteException if the email is already registered
     */
    public BusinessOwner registerOwner(String name, String email, String password, String businessName,
            BusinessType type) throws SaveBiteException {
        BusinessOwner owner = new BusinessOwner(name, email, password, businessName, type);
        addUser(owner);
        return owner;
    }

    private void addUser(User user) throws SaveBiteException {
        if (!users.add(user)) {
            throw new SaveBiteException("email already registered");
        }
        usersByEmail.put(user.getEmail(), user);
        fireEvent(EventType.ADDED, user);
    }

    /**
     * Deletes a user.
     *
     * @param user the user to delete
     * @throws SaveBiteException if the user has orders
     */
    public void deleteUser(User user) throws SaveBiteException {
        if (!users.contains(user)) {
            throw new SaveBiteException("user not found");
        }
        if (user instanceof Customer && !((Customer) user).getOrders().isEmpty()) {
            throw new SaveBiteException("user has orders, cant be deleted");
        }
        if (user instanceof BusinessOwner) {
            for (FoodListing listing : ((BusinessOwner) user).getListings()) {
                if (!listing.getOrders().isEmpty()) {
                    throw new SaveBiteException("a listing of this owner has orders, cant be deleted");
                }
            }
        }
        users.remove(user);
        usersByEmail.remove(user.getEmail());
        fireEvent(EventType.REMOVED, user);
    }

    /**
     * Logs in with email and password.
     *
     * @param email the email
     * @param password the password
     * @return the logged in user
     * @throws SaveBiteException if the email or password is wrong
     */
    public User login(String email, String password) throws SaveBiteException {
        User user = usersByEmail.get(User.normalizeEmail(email));
        if (user == null || !user.checkPassword(password)) {
            throw new SaveBiteException("wrong email or password");
        }
        return user;
    }

    // listings

    /**
     * Adds a new listing for the owner.
     *
     * @param owner the owner
     * @param name name of the food
     * @param price the price
     * @param quantity how many there are
     * @return the new listing
     * @throws SaveBiteException if the price or quantity is not valid
     */
    public FoodListing addListing(BusinessOwner owner, String name, double price, int quantity)
            throws SaveBiteException {
        FoodListing listing = owner.addListing(name, price, quantity);
        fireEvent(EventType.ADDED, listing);
        return listing;
    }

    /**
     * Removes a listing if it has no orders.
     *
     * @param listing the listing to remove
     * @throws SaveBiteException if the listing has orders
     */
    public void removeListing(FoodListing listing) throws SaveBiteException {
        if (!listing.getOrders().isEmpty()) {
            throw new SaveBiteException("listing has orders, cant be removed");
        }
        listing.getOwner().removeListing(listing);
        fireEvent(EventType.REMOVED, listing);
    }

    // orders

    /**
     * Creates a purchase order for the customer.
     *
     * @param customer the customer who buys
     * @param listing the listing
     * @return the new order
     * @throws SaveBiteException if it is sold out
     */
    public PurchaseOrder placeOrder(Customer customer, FoodListing listing) throws SaveBiteException {
        checkOrder(customer);
        listing.takeOne();
        PurchaseOrder order = new PurchaseOrder(customer, listing);
        addOrder(order);
        fireEvent(EventType.ADDED, order);
        return order;
    }

    /**
     * Creates a donation for the customer.
     *
     * @param customer the customer who donates
     * @param listing the listing
     * @return the new donation
     * @throws SaveBiteException if it is sold out
     */
    public SuspendedMealDonation placeDonation(Customer customer, FoodListing listing) throws SaveBiteException {
        checkOrder(customer);
        listing.takeOne();
        SuspendedMealDonation donation = new SuspendedMealDonation(customer, listing);
        addOrder(donation);
        fireEvent(EventType.ADDED, donation);
        return donation;
    }

    private void checkOrder(Customer customer) throws SaveBiteException {
        if (!users.contains(customer)) {
            throw new SaveBiteException("customer is not registered");
        }
    }

    private void addOrder(Order order) {
        orders.add(order);
        order.getCustomer().addOrder(order);
        order.getListing().addOrder(order);
    }

    /**
     * Marks a purchase order as collected.
     *
     * @param order the order
     * @throws SaveBiteException if it was already collected
     */
    public void collectOrder(PurchaseOrder order) throws SaveBiteException {
        order.complete();
        fireEvent(EventType.UPDATED, order);
    }

    /**
     * A person in need claims a donation.
     *
     * @param person the person in need
     * @param donation the donation
     * @throws SaveBiteException if it was already claimed
     */
    public void claimDonation(PersonInNeed person, SuspendedMealDonation donation) throws SaveBiteException {
        person.claimSuspendedMeal(donation);
        fireEvent(EventType.UPDATED, donation);
    }

    /**
     * Deletes an order that is not completed yet.
     *
     * @param order the order to delete
     * @throws SaveBiteException if the order is already completed
     */
    public void deleteOrder(Order order) throws SaveBiteException {
        if (order.getStatus() == OrderStatus.COLLECTED) {
            throw new OrderAlreadyCompletedException("this order was already completed");
        }
        if (order.getStatus() == OrderStatus.CLAIMED) {
            throw new OrderAlreadyCompletedException("this meal was already claimed");
        }
        orders.remove(order);
        order.getCustomer().removeOrder(order);
        order.getListing().removeOrder(order);
        order.getListing().giveBack();
        fireEvent(EventType.REMOVED, order);
    }

    // display getters

    /**
     * Gets the orders of a customer.
     *
     * @param customer the customer
     * @return list of orders
     */
    public ArrayList<Order> getOrdersOf(Customer customer) {
        return customer.getOrders();
    }

    /**
     * Gets the orders made on the listings of an owner.
     *
     * @param owner the owner
     * @return orders sorted by id
     */
    public ArrayList<Order> getOrdersFor(BusinessOwner owner) {
        ArrayList<Order> result = new ArrayList<>();
        for (FoodListing listing : owner.getListings()) {
            result.addAll(listing.getOrders());
        }
        result.sort((a, b) -> a.getOrderId() - b.getOrderId());
        return result;
    }

    /**
     * Gets the donations that are not claimed yet.
     *
     * @return list of donations
     */
    public ArrayList<SuspendedMealDonation> getAvailableDonations() {
        ArrayList<SuspendedMealDonation> result = new ArrayList<>();
        for (Order order : orders) {
            if (order instanceof SuspendedMealDonation && order.getStatus() == OrderStatus.AVAILABLE) {
                result.add((SuspendedMealDonation) order);
            }
        }
        return result;
    }

    /**
     * Gets all listings that are not sold out.
     *
     * @return listings sorted by price
     */
    public ArrayList<FoodListing> getAllListings() {
        ArrayList<FoodListing> result = new ArrayList<>();
        for (User user : users) {
            if (user instanceof BusinessOwner) {
                for (FoodListing listing : ((BusinessOwner) user).getListings()) {
                    if (listing.getQuantity() > 0) {
                        result.add(listing);
                    }
                }
            }
        }
        Collections.sort(result);
        return result;
    }

    /**
     * Gets the listings of an owner.
     *
     * @param owner the owner
     * @return list of listings
     */
    public ArrayList<FoodListing> getListingsOf(BusinessOwner owner) {
        return owner.getListings();
    }

    /**
     * Number of registered users.
     *
     * @return the count
     */
    public int getUserCount() {
        return users.size();
    }

    /**
     * Number of orders.
     *
     * @return the count
     */
    public int getOrderCount() {
        return orders.size();
    }

    // search

    /**
     * Searches the listings.
     *
     * @param keyword the word to search
     * @return matching listings
     */
    public ArrayList<FoodListing> searchListings(String keyword) {
        return search(getAllListings(), keyword);
    }

    /**
     * Searches listings, orders and users together.
     *
     * @param keyword the word to search
     * @return everything that matches
     */
    public ArrayList<Searchable> searchEverything(String keyword) {
        ArrayList<Searchable> all = new ArrayList<>();
        all.addAll(getAllListings());
        all.addAll(orders);
        all.addAll(users);
        return search(all, keyword);
    }

    /**
     * Generic search method.
     */
    private <T extends Searchable> ArrayList<T> search(Collection<T> items, String keyword) {
        ArrayList<T> result = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        for (T item : items) {
            if (item.matches(lowerKeyword)) {
                result.add(item);
            }
        }
        return result;
    }

    // calculations

    /**
     * Gets the total of a user.
     *
     * @param user the user
     * @return total spent or earned
     */
    public double getTotalFor(User user) {
        return user.calculateTotal();
    }

    /**
     * Calculates how many meals were saved.
     *
     * @return number of collected and claimed orders
     */
    public int calculateTotalMealsSaved() {
        int count = 0;
        for (Order order : orders) {
            if (order.getStatus() == OrderStatus.COLLECTED || order.getStatus() == OrderStatus.CLAIMED) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts the donations waiting to be claimed.
     *
     * @return the count
     */
    public int countAvailableSuspendedMeals() {
        return getAvailableDonations().size();
    }

    // files

    /**
     * Saves the users to the file.
     *
     * @throws SaveBiteException if the file cant be written
     */
    public void saveData() throws SaveBiteException {
        new FileManager<HashSet<User>>().save(users, DATA_FILE);
    }

    /**
     * Loads the users from the file.
     *
     * @throws SaveBiteException if the file cant be read
     */
    public void loadData() throws SaveBiteException {
        if (!new File(DATA_FILE).exists()) {
            return;
        }
        HashSet<User> loaded = new FileManager<HashSet<User>>().load(DATA_FILE);
        users.clear();
        users.addAll(loaded);

        orders.clear();
        for (User user : users) {
            if (user instanceof Customer) {
                orders.addAll(((Customer) user).getOrders());
            }
        }
        orders.sort((a, b) -> a.getOrderId() - b.getOrderId());

        usersByEmail.clear();
        int biggestUserId = 0;
        for (User user : users) {
            usersByEmail.put(user.getEmail(), user);
            biggestUserId = Math.max(biggestUserId, user.getUserId());
        }
        int biggestOrderId = 0;
        for (Order order : orders) {
            biggestOrderId = Math.max(biggestOrderId, order.getOrderId());
        }
        User.setNextUserId(biggestUserId + 1);
        Order.setNextOrderId(biggestOrderId + 1);

        fireEvent(EventType.LOADED, null);
    }

    /**
     * Saves the last email for the login window.
     *
     * @param email the email
     * @throws SaveBiteException if the file cant be written
     */
    public void saveLastEmail(String email) throws SaveBiteException {
        new FileManager<String>().save(email, SETTINGS_FILE);
    }

    /**
     * Loads the last email.
     *
     * @return the email, or empty if there is none
     */
    public String loadLastEmail() {
        try {
            return new FileManager<String>().load(SETTINGS_FILE);
        } catch (SaveBiteException e) {
            return "";
        }
    }

    // listeners

    /**
     * Adds a listener for data changes.
     *
     * @param listener the listener to add
     */
    public void addListener(SaveBiteListener listener) {
        listeners.add(listener);
    }

    /**
     * Removes a listener.
     *
     * @param listener the listener to remove
     */
    public void removeListener(SaveBiteListener listener) {
        listeners.remove(listener);
    }

    /**
     * Sends the event to all listeners.
     */
    private void fireEvent(EventType type, Object item) {
        SaveBiteEvent event = new SaveBiteEvent(this, type, item);
        for (SaveBiteListener listener : listeners) {
            listener.onDataChanged(event);
        }
    }
}
