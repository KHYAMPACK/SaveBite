package savebite.model;

import java.util.ArrayList;

/**
 * Business owner user. Has a list of food listings.
 */
@Developer(name = "Can", studentId = "22503511")
public class BusinessOwner extends User {

    private static final long serialVersionUID = 1L;

    private final String businessName;
    private final BusinessType businessType;
    private final ArrayList<FoodListing> listings = new ArrayList<>();

    BusinessOwner(String name, String email, String password, String businessName, BusinessType businessType)
            throws SaveBiteException {
        super(name, email, password);
        this.businessName = Check.notBlank(businessName, "business name");
        if (businessType == null) {
            throw new SaveBiteException("business type is required");
        }
        this.businessType = businessType;
    }

    FoodListing addListing(String name, double price, int quantity) throws SaveBiteException {
        FoodListing listing = new FoodListing(name, price, quantity, this);
        listings.add(listing);
        return listing;
    }

    void removeListing(FoodListing listing) {
        listings.remove(listing);
    }

    ArrayList<FoodListing> getListings() {
        return listings;
    }

    /**
     * Total income from all listings.
     */
    @Override
    public double calculateTotal() {
        double income = 0;
        for (FoodListing listing : listings) {
            for (Order order : listing.getOrders()) {
                income += order.getAmount();
            }
        }
        return income;
    }

    public String getBusinessName() {
        return businessName;
    }

    public BusinessType getBusinessType() {
        return businessType;
    }

    @Override
    public String toString() {
        return businessName + " (" + businessType + ") - " + listings.size() + " listings";
    }
}
