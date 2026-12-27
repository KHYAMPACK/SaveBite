package savebite.model;

/**
 * Creates sample data and saves it.
 */
@Developer(name = "Can", studentId = "22503511")
public final class SampleData {

    private SampleData() {
    }

    /**
     * Creates the sample data.
     *
     * @param args not used
     * @throws SaveBiteException if saving fails
     */
    public static void main(String[] args) throws SaveBiteException {
        SaveBiteSystem system = new SaveBiteSystem();

        BusinessOwner owner = system.registerOwner("Ayse Demir", "owner@example.com", "demo1234",
                "Kizilay Firin", BusinessType.BAKERY);
        FoodListing bread = system.addListing(owner, "Bread", 12.50, 5);
        FoodListing simitBox = system.addListing(owner, "Simit box", 20.00, 3);

        Customer ali = system.registerCustomer("Ali Kaya", "ali@example.com", "demo1234");
        Student zeynep = system.registerStudent("Zeynep Arslan", "zeynep@example.com", "demo1234", "22100001");
        PersonInNeed hasan = system.registerPersonInNeed("Hasan Yildiz", "hasan@example.com", "demo1234");

        system.placeOrder(ali, bread);
        system.collectOrder(system.placeOrder(zeynep, simitBox));
        system.placeDonation(ali, bread);
        system.claimDonation(hasan, system.placeDonation(zeynep, simitBox));

        system.saveData();
        System.out.println("saved " + system.getUserCount() + " users, " + system.getOrderCount() + " orders");
    }
}
