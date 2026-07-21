import javax.swing.*;
import ui.Dashboard;

/**
 * Application entry point. This is the ONLY class with a main() method.
 * It just sets a nicer-looking Look and Feel and then shows the Dashboard window.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // If the system look and feel can't be set, just continue with the default one.
            System.out.println("Could not set system look and feel, using default.");
        }

        SwingUtilities.invokeLater(() -> {
            Dashboard dashboard = new Dashboard();
            dashboard.setVisible(true);
        });
    }
}
