package savebite.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SaveBiteSystemTest {

    private SaveBiteSystem system;
    private BusinessOwner owner;
    private FoodListing bread;
    private Customer customer;
    private Student student;
    private PersonInNeed person;

    @BeforeEach
    void setUp() throws SaveBiteException {
        system = new SaveBiteSystem();
        owner = system.registerOwner("Ayse Demir", "owner@example.com", "demo1234", "Kizilay Firin",
                BusinessType.BAKERY);
        bread = system.addListing(owner, "Bread", 12.50, 5);
        customer = system.registerCustomer("Ali Kaya", "ali@example.com", "demo1234");
        student = system.registerStudent("Zeynep Arslan", "zeynep@example.com", "demo1234", "22100001");
        person = system.registerPersonInNeed("Hasan Yildiz", "hasan@example.com", "demo1234");
    }

    @Test
    void testClaimTwice() throws SaveBiteException {
        SuspendedMealDonation donation = system.placeDonation(customer, bread);

        system.claimDonation(person, donation);
        assertEquals(OrderStatus.CLAIMED, donation.getStatus());

        // second claim should throw
        assertThrows(OrderAlreadyCompletedException.class, () -> system.claimDonation(person, donation));
    }

    @Test
    void testSoldOut() throws SaveBiteException {
        FoodListing simit = system.addListing(owner, "Simit box", 20.00, 1);

        system.placeOrder(customer, simit);
        assertEquals(0, simit.getQuantity());

        // sold out now
        assertThrows(SaveBiteException.class, () -> system.placeOrder(student, simit));
        assertEquals(1, system.getOrderCount());
    }

    @Test
    void testTotals() throws SaveBiteException {
        system.placeOrder(customer, bread);
        system.placeOrder(student, bread);

        // 12.50 + 10.00 (student discount)
        double customers = system.getTotalFor(customer) + system.getTotalFor(student);
        assertEquals(22.50, customers, 0.001);
        assertEquals(customers, system.getTotalFor(owner), 0.001);
    }

    @Test
    void testCancelOrder() throws SaveBiteException {
        PurchaseOrder order = system.placeOrder(customer, bread);
        assertEquals(4, bread.getQuantity());

        system.deleteOrder(order);
        assertEquals(5, bread.getQuantity());
        assertEquals(0, system.getTotalFor(owner), 0.001);

        // a collected order cant be cancelled
        PurchaseOrder collected = system.placeOrder(customer, bread);
        system.collectOrder(collected);
        assertThrows(OrderAlreadyCompletedException.class, () -> system.deleteOrder(collected));
    }
}
