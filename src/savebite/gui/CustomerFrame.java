package savebite.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import savebite.model.Customer;
import savebite.model.Developer;
import savebite.model.FoodListing;
import savebite.model.Order;
import savebite.model.PersonInNeed;
import savebite.model.SaveBiteEvent;
import savebite.model.SaveBiteException;
import savebite.model.SaveBiteListener;
import savebite.model.SaveBiteSystem;
import savebite.model.SuspendedMealDonation;

/**
 * Window for customers.
 */
@Developer(name = "Boran Efe", studentId = "22503026")
public class CustomerFrame extends JFrame implements SaveBiteListener {

    private static final long serialVersionUID = 1L;

    private final SaveBiteSystem system;
    private final Customer customer;

    private final JTextField searchField = new JTextField(20);
    private final JList<FoodListing> listingList = new JList<>();
    private final JList<Order> orderList = new JList<>();
    private final JList<SuspendedMealDonation> donationList = new JList<>();
    private final JTextArea summaryArea = new JTextArea(4, 40);

    /**
     * Creates the window.
     *
     * @param system the system
     * @param customer the logged in customer
     */
    public CustomerFrame(SaveBiteSystem system, Customer customer) {
        super("SaveBite - " + customer.getName());
        this.system = system;
        this.customer = customer;
        boolean personInNeed = customer instanceof PersonInNeed;

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show all");
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        listingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        donationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel lists = new JPanel(new GridLayout(1, personInNeed ? 3 : 2, 5, 5));
        lists.add(scrollWithTitle("Listings", listingList));
        lists.add(scrollWithTitle("My orders", orderList));
        if (personInNeed) {
            lists.add(scrollWithTitle("Available donations", donationList));
        }

        JButton buyButton = new JButton("Buy");
        JButton donateButton = new JButton("Donate");
        JButton cancelOrderButton = new JButton("Cancel order");
        JButton claimButton = new JButton("Claim");
        JButton summaryButton = new JButton("Summary");
        JButton deleteAccountButton = new JButton("Delete my account");
        JButton saveButton = new JButton("Save");
        JButton logoutButton = new JButton("Logout");
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(buyButton);
        buttons.add(donateButton);
        buttons.add(cancelOrderButton);
        if (personInNeed) {
            buttons.add(claimButton);
        }
        buttons.add(summaryButton);
        buttons.add(deleteAccountButton);
        buttons.add(saveButton);
        buttons.add(logoutButton);

        summaryArea.setEditable(false);
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(5, 5));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(searchPanel, BorderLayout.NORTH);
        content.add(lists, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        searchButton.addActionListener(e -> search());
        showAllButton.addActionListener(e -> showAll());
        buyButton.addActionListener(e -> buy());
        donateButton.addActionListener(e -> donate());
        cancelOrderButton.addActionListener(e -> cancelOrder());
        claimButton.addActionListener(e -> claim());
        summaryButton.addActionListener(e -> showSummary());
        deleteAccountButton.addActionListener(e -> deleteAccount());
        saveButton.addActionListener(e -> save());
        logoutButton.addActionListener(e -> logout());

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });

        system.addListener(this);
        refresh();

        setSize(1000, 520);
        setLocationRelativeTo(null);
    }

    // puts the list in a scroll pane with a title around it
    private JScrollPane scrollWithTitle(String title, JList<?> list) {
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
    }

    @Override
    public void onDataChanged(SaveBiteEvent event) {
        refresh();
    }

    private void refresh() {
        listingList.setListData(system.getAllListings().toArray(new FoodListing[0]));
        orderList.setListData(system.getOrdersOf(customer).toArray(new Order[0]));
        donationList.setListData(system.getAvailableDonations().toArray(new SuspendedMealDonation[0]));
    }

    private void showAll() {
        listingList.setListData(system.getAllListings().toArray(new FoodListing[0]));
    }

    private void search() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            showError("search cant be empty");
            return;
        }
        ArrayList<FoodListing> found = system.searchListings(keyword);
        listingList.setListData(found.toArray(new FoodListing[0]));
        if (found.isEmpty()) {
            summaryArea.setText("no listings found");
        }
    }

    private void buy() {
        FoodListing listing = listingList.getSelectedValue();
        if (listing == null) {
            showError("please select an item");
            return;
        }
        try {
            system.placeOrder(customer, listing);
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void donate() {
        FoodListing listing = listingList.getSelectedValue();
        if (listing == null) {
            showError("please select an item");
            return;
        }
        try {
            system.placeDonation(customer, listing);
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void cancelOrder() {
        Order order = orderList.getSelectedValue();
        if (order == null) {
            showError("please select an item");
            return;
        }
        try {
            system.deleteOrder(order);
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void claim() {
        SuspendedMealDonation donation = donationList.getSelectedValue();
        if (donation == null) {
            showError("please select an item");
            return;
        }
        // claim button is only shown to people in need
        PersonInNeed person = (PersonInNeed) customer;
        try {
            system.claimDonation(person, donation);
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void showSummary() {
        summaryArea.setText("my total spent: " + String.format("%.2f TL", system.getTotalFor(customer))
                + "\nmeals saved: " + system.calculateTotalMealsSaved()
                + "\nsuspended meals waiting: " + system.countAvailableSuspendedMeals());
    }

    private void deleteAccount() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete your account?",
                "Delete account", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                system.deleteUser(customer);
                JOptionPane.showMessageDialog(this, "your account is deleted");
                logout();
            } catch (SaveBiteException e) {
                showError(e.getMessage());
            }
        }
    }

    private void save() {
        try {
            system.saveData();
            JOptionPane.showMessageDialog(this, "saved");
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void logout() {
        system.removeListener(this);
        dispose();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
