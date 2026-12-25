package pawcare;

import pawcare.db.DatabaseManager;
import pawcare.manager.*;
import pawcare.ui.PawCareGUI;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point: applies the Nimbus Look & Feel, loads persisted data, and launches the GUI. */
public class Main {
    public static void main(String[] args) {
        applyNimbusLookAndFeel();

        // 1. Initialize SQLite tables
        DatabaseManager.initializeDatabase();

        // 2. Create and load managers from SQLite
        AnimalRegistry animalRegistry = new AnimalRegistry();
        animalRegistry.loadFromDatabase();

        AdoptionManager adoptionManager = new AdoptionManager(animalRegistry);
        adoptionManager.loadFromDatabase();

        VolunteerManager volunteerManager = new VolunteerManager();
        volunteerManager.loadFromDatabase();

        InventoryManager inventoryManager = new InventoryManager(50);
        inventoryManager.loadFromDatabase();
        inventoryManager.setCurrentOccupancy(animalRegistry.countByAvailability(true));

        ReportGenerator reportGenerator = new ReportGenerator(
            animalRegistry, adoptionManager, inventoryManager
        );

        // 3. Launch Swing GUI
        SwingUtilities.invokeLater(() -> {
            new PawCareGUI(
                animalRegistry,
                adoptionManager,
                volunteerManager,
                inventoryManager,
                reportGenerator
            );
        });
    }

    /** Selects the Nimbus Look & Feel when available, otherwise keeps the platform default. */
    private static void applyNimbusLookAndFeel() {
        try {
            // Look up Nimbus by display name instead of hard-coding its platform-specific class name.
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // Keep the platform default Look and Feel when Nimbus is unavailable.
        }
    }
}