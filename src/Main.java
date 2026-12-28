import gui.LoginFrame;
import service.ParcelManager;
import util.FileHandler;
import javax.swing.*;

public class Main {

    // -------------------------------------------------------------------------
    // Application Entry Point
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        // Run Swing UI setup on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            ParcelManager manager = new ParcelManager();        // Shared business logic (Role 2)

            FileHandler fileHandler = new FileHandler("data");  // CSV folder (Role 2)
            fileHandler.loadAll(manager);                       // Load staff/residents/shelves/parcels

            LoginFrame login = new LoginFrame(manager);         // Staff login screen (Role 3)
            login.createAndShowGUI();
        });
    }
}
