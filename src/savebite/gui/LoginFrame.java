package savebite.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import savebite.model.BusinessOwner;
import savebite.model.Customer;
import savebite.model.Developer;
import savebite.model.SaveBiteException;
import savebite.model.SaveBiteSystem;
import savebite.model.User;

/**
 * Login window.
 */
@Developer(name = "Kaan", studentId = "22502467")
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final SaveBiteSystem system;

    private final JLabel statusLabel = new JLabel(" ");
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    /**
     * Creates the login window.
     *
     * @param system the system
     */
    public LoginFrame(SaveBiteSystem system) {
        super("SaveBite - Login");
        this.system = system;

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        JButton aboutButton = new JButton("About");
        JButton exitButton = new JButton("Exit");

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> openRegister());
        aboutButton.addActionListener(e -> new AboutFrame().setVisible(true));
        exitButton.addActionListener(e -> exitApp());

        JPanel buttonRow = new JPanel();
        buttonRow.add(loginButton);
        buttonRow.add(registerButton);
        buttonRow.add(aboutButton);
        buttonRow.add(exitButton);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));

        setLayout(new BorderLayout());
        add(statusLabel, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttonRow, BorderLayout.SOUTH);

        // pressing enter in the password box logs in
        getRootPane().setDefaultButton(loginButton);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApp();
            }
        });

        emailField.setText(system.loadLastEmail());
        statusLabel.setText("loaded " + system.getUserCount() + " users, " + system.getOrderCount() + " orders");

        pack();
        setLocationRelativeTo(null);
    }

    private void openRegister() {
        RegisterFrame register = new RegisterFrame(system);
        register.setVisible(true);
    }

    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        try {
            User user = system.login(email, password);
            if (user instanceof BusinessOwner) {
                new OwnerFrame(system, (BusinessOwner) user).setVisible(true);
            } else {
                new CustomerFrame(system, (Customer) user).setVisible(true);
            }
            system.saveLastEmail(user.getEmail());
            emailField.setText("");
            passwordField.setText("");
        } catch (SaveBiteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Saves the data and exits.
     */
    private void exitApp() {
        boolean canClose = true;
        try {
            system.saveData();
        } catch (SaveBiteException e) {
            int answer = JOptionPane.showConfirmDialog(this, "could not save, close anyway?", "SaveBite",
                    JOptionPane.YES_NO_OPTION);
            canClose = (answer == JOptionPane.YES_OPTION);
        }
        if (canClose) {
            System.exit(0);
        }
    }
}
