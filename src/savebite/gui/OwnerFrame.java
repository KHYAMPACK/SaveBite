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

import savebite.model.BusinessOwner;
import savebite.model.Developer;
import savebite.model.FoodListing;
import savebite.model.Order;
import savebite.model.PurchaseOrder;
import savebite.model.SaveBiteEvent;
import savebite.model.SaveBiteException;
import savebite.model.SaveBiteListener;
import savebite.model.SaveBiteSystem;
import savebite.model.Searchable;

/**
 * Window for business owners.
 */
@Developer(name = "Can", studentId = "22503511")
public class OwnerFrame extends JFrame implements SaveBiteListener {

    private static final long serialVersionUID = 1L;

    private final SaveBiteSystem system;
    private final BusinessOwner owner;

    private final JTextField foodNameField = new JTextField(12);
    private final JTextField priceField = new JTextField(6);
    private final JTextField quantityField = new JTextField(4);
    private final JTextField searchField = new JTextField(15);
    private final JList<FoodListing> listingList = new JList<>();
    private final JList<Order> orderList = new JList<>();
    private final JTextArea resultArea = new JTextArea(6, 40);

    /**
     * Creates the window.
     *
     * @param system the system
     * @param owner the logged in owner
     */
    public OwnerFrame(SaveBiteSystem system, BusinessOwner owner) {
        super("SaveBite - " + owner.getName());
        this.system = system;
        this.owner = owner;

        // top part: adding a new listing + searching
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addRow.add(new JLabel("Food name:"));
        addRow.add(foodNameField);
        addRow.add(new JLabel("Price:"));
        addRow.add(priceField);
        addRow.add(new JLabel("Quantity:"));
        addRow.add(quantityField);
        JButton addBtn = new JButton("Add listing");
        addBtn.addActionListener(e -> addListing());
        addRow.add(addBtn);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);
        JButton searchBtn = new JButton("Search all");
        searchBtn.addActionListener(e -> searchAll());
        searchRow.add(searchBtn);

        JPanel northPanel = new JPanel(new GridLayout(2, 1));
        northPanel.add(addRow);
        northPanel.add(searchRow);

        // middle part: the two lists
        listingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listingScroll = new JScrollPane(listingList);
        listingScroll.setBorder(BorderFactory.createTitledBorder("My listings"));
        JScrollPane orderScroll = new JScrollPane(orderList);
        orderScroll.setBorder(BorderFactory.createTitledBorder("Orders on my listings"));
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        centerPanel.add(listingScroll);
        centerPanel.add(orderScroll);

        // bottom part: result text + buttons
        JPanel btnPanel = new JPanel();
        JButton removeBtn = new JButton("Remove listing");
        removeBtn.addActionListener(e -> removeListing());
        btnPanel.add(removeBtn);
        JButton myListingsBtn = new JButton("My listings");
        myListingsBtn.addActionListener(e -> refresh());
        btnPanel.add(myListingsBtn);
        JButton collectedBtn = new JButton("Mark collected");
        collectedBtn.addActionListener(e -> markCollected());
        btnPanel.add(collectedBtn);
        JButton incomeBtn = new JButton("Income");
        incomeBtn.addActionListener(e -> showIncome());
        btnPanel.add(incomeBtn);
        JButton deleteBtn = new JButton("Delete my account");
        deleteBtn.addActionListener(e -> deleteAccount());
        btnPanel.add(deleteBtn);
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveAll());
        btnPanel.add(saveBtn);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> closeWindow());
        btnPanel.add(logoutBtn);

        resultArea.setEditable(false);
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        southPanel.add(btnPanel, BorderLayout.SOUTH);

        JPanel root = (JPanel) getContentPane();
        root.setLayout(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        root.add(northPanel, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(southPanel, BorderLayout.SOUTH);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeWindow();
            }
        });

        system.addListener(this);
        refresh();

        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    @Override
    public void onDataChanged(SaveBiteEvent event) {
        refresh();
    }

    private void refresh() {
        listingList.setListData(system.getListingsOf(owner).toArray(new FoodListing[0]));
        orderList.setListData(system.getOrdersFor(owner).toArray(new Order[0]));
    }

    private void addListing() {
        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            showError("price must be a number");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            showError("quantity must be a whole number");
            return;
        }

        try {
            system.addListing(owner, foodNameField.getText(), price, quantity);
            foodNameField.setText("");
            priceField.setText("");
            quantityField.setText("");
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void removeListing() {
        FoodListing listing = listingList.getSelectedValue();
        if (listing == null) {
            showError("please select an item");
            return;
        }
        try {
            system.removeListing(listing);
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void markCollected() {
        Order order = orderList.getSelectedValue();
        if (order == null) {
            showError("please select an item");
            return;
        }
        if (!(order instanceof PurchaseOrder)) {
            showError("only a purchase can be collected");
            return;
        }
        try {
            system.collectOrder((PurchaseOrder) order);
        } catch (SaveBiteException e) {
            showError(e.getMessage());
        }
    }

    private void searchAll() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            showError("search cant be empty");
            return;
        }
        ArrayList<Searchable> found = system.searchEverything(keyword);
        if (found.isEmpty()) {
            resultArea.setText("nothing found");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Searchable item : found) {
            text.append(item).append("\n");
        }
        resultArea.setText(text.toString());
    }

    private void showIncome() {
        resultArea.setText("income: " + String.format("%.2f TL", system.getTotalFor(owner)));
    }

    private void deleteAccount() {
        if (JOptionPane.showConfirmDialog(this, "Your account will be deleted. Continue?",
                "SaveBite", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            system.deleteUser(owner);
        } catch (SaveBiteException ex) {
            showError(ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "Account deleted.");
        closeWindow();
    }

    private void saveAll() {
        try {
            system.saveData();
            resultArea.setText("data saved");
        } catch (SaveBiteException ex) {
            showError("could not save: " + ex.getMessage());
        }
    }

    // used by logout button, the X button and after deleting the account
    private void closeWindow() {
        system.removeListener(this);
        setVisible(false);
        dispose();
    }

    private void showError(String text) {
        JOptionPane.showMessageDialog(this, text, getTitle(), JOptionPane.WARNING_MESSAGE);
    }
}
