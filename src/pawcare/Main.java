package pawcare;

import pawcare.db.DatabaseManager;
import pawcare.manager.*;
import pawcare.ui.PawCareGUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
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
}