import exception.InvalidInputException;
import gui.MainFrame;
import logic.LaundryManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// The program starts here.
public class Main {
    public static void main(String[] args) {
        final LaundryManager manager;
        try {
            manager = new LaundryManager(); // opens the database and loads the saved records
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (manager.isFirstRun()) {
            manager.loadSampleData(); // sample data is added only the first time
        }
        Runtime.getRuntime().addShutdownHook(new Thread(() -> manager.close()));
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });
    }
}