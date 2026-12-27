package savebite.gui;

import javax.swing.JOptionPane;

import savebite.model.Developer;
import savebite.model.SaveBiteException;
import savebite.model.SaveBiteSystem;

/**
 * Starts the program.
 */
@Developer(name = "Mert", studentId = "22503239")
public final class Main {

    private Main() {
    }

    /**
     * Main method.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SaveBiteSystem system = new SaveBiteSystem();
        try {
            system.loadData();
        } catch (SaveBiteException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "SaveBite", JOptionPane.ERROR_MESSAGE);
        }
        LoginFrame login = new LoginFrame(system);
        login.setVisible(true);
    }
}
