package savebite.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import savebite.model.BusinessOwner;
import savebite.model.BusinessType;
import savebite.model.Check;
import savebite.model.Customer;
import savebite.model.Developer;
import savebite.model.DeveloperReport;
import savebite.model.EventType;
import savebite.model.FileManager;
import savebite.model.FoodListing;
import savebite.model.Order;
import savebite.model.OrderAlreadyCompletedException;
import savebite.model.OrderStatus;
import savebite.model.PersonInNeed;
import savebite.model.PurchaseOrder;
import savebite.model.SampleData;
import savebite.model.SaveBiteEvent;
import savebite.model.SaveBiteException;
import savebite.model.SaveBiteListener;
import savebite.model.SaveBiteSystem;
import savebite.model.Searchable;
import savebite.model.Student;
import savebite.model.SuspendedMealDonation;
import savebite.model.User;
import savebite.model.UserType;

/**
 * About window, shows the developers of each class.
 */
@Developer(name = "Mert", studentId = "22503239")
public class AboutFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Every class of the project, in the order they are shown. */
    private static final Class<?>[] PROJECT_CLASSES = {
        // model
        User.class, Customer.class, Student.class, PersonInNeed.class, BusinessOwner.class,
        FoodListing.class, Order.class, PurchaseOrder.class, SuspendedMealDonation.class,
        SaveBiteSystem.class, FileManager.class, Check.class, SampleData.class,
        SaveBiteException.class, OrderAlreadyCompletedException.class,
        Searchable.class, SaveBiteListener.class, SaveBiteEvent.class,
        BusinessType.class, OrderStatus.class, UserType.class, EventType.class,
        Developer.class, DeveloperReport.class,
        // gui
        Main.class, LoginFrame.class, RegisterFrame.class, CustomerFrame.class, OwnerFrame.class,
        AboutFrame.class
    };

    /**
     * Creates the window with the developer report in a text area.
     */
    public AboutFrame() {
        super("SaveBite - About");

        JTextArea reportArea = new JTextArea(DeveloperReport.build(PROJECT_CLASSES), 20, 45);
        reportArea.setEditable(false);
        reportArea.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Who wrote what"));

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(closeButton);

        add(scroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
}
