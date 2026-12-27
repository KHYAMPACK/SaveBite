package savebite.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import savebite.model.BusinessType;
import savebite.model.Developer;
import savebite.model.SaveBiteException;
import savebite.model.SaveBiteSystem;
import savebite.model.UserType;

/**
 * Register window.
 */
@Developer(name = "Kaan", studentId = "22502467")
public class RegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final SaveBiteSystem system;

    private final JComboBox<UserType> typeBox = new JComboBox<>(UserType.values());
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JTextField studentIdField = new JTextField(20);
    private final JTextField businessNameField = new JTextField(20);
    private final JComboBox<BusinessType> businessTypeBox = new JComboBox<>(BusinessType.values());

    /**
     * Creates the register window.
     *
     * @param system the system
     */
    public RegisterFrame(SaveBiteSystem system) {
        super("SaveBite - Register");
        this.system = system;

        JPanel fields = new JPanel(new GridLayout(7, 2, 5, 5));
        fields.add(new JLabel("User type:"));
        fields.add(typeBox);
        fields.add(new JLabel("Name:"));
        fields.add(nameField);
        fields.add(new JLabel("Email:"));
        fields.add(emailField);
        fields.add(new JLabel("Password:"));
        fields.add(passwordField);
        fields.add(new JLabel("Student id:"));
        fields.add(studentIdField);
        fields.add(new JLabel("Business name:"));
        fields.add(businessNameField);
        fields.add(new JLabel("Business type:"));
        fields.add(businessTypeBox);

        fields.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");
        registerButton.addActionListener(e -> register());
        cancelButton.addActionListener(e -> dispose());
        typeBox.addActionListener(e -> updateActiveFields());

        JPanel buttonRow = new JPanel();
        buttonRow.add(registerButton);
        buttonRow.add(cancelButton);

        setLayout(new BorderLayout());
        add(fields, BorderLayout.CENTER);
        add(buttonRow, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(registerButton);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        updateActiveFields();
        pack();
        setLocationRelativeTo(null);
    }

    // only the fields for the selected type can be typed in
    private void updateActiveFields() {
        UserType type = (UserType) typeBox.getSelectedItem();
        boolean isStudent = type == UserType.STUDENT;
        boolean isOwner = type == UserType.BUSINESS_OWNER;
        studentIdField.setEnabled(isStudent);
        businessNameField.setEnabled(isOwner);
        businessTypeBox.setEnabled(isOwner);
    }

    private void register() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        UserType type = (UserType) typeBox.getSelectedItem();
        try {
            if (type == UserType.STUDENT) {
                system.registerStudent(name, email, password, studentIdField.getText());
            } else if (type == UserType.PERSON_IN_NEED) {
                system.registerPersonInNeed(name, email, password);
            } else if (type == UserType.BUSINESS_OWNER) {
                system.registerOwner(name, email, password, businessNameField.getText(),
                        (BusinessType) businessTypeBox.getSelectedItem());
            } else {
                system.registerCustomer(name, email, password);
            }
            JOptionPane.showMessageDialog(this, "Registered! You can login now.");
            dispose();
        } catch (SaveBiteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Register failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
