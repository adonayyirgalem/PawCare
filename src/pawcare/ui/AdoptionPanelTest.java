
package pawcare.ui;

import pawcare.manager.AdoptionManager;
import pawcare.manager.AnimalRegistry;
import pawcare.db.DatabaseManager;
import pawcare.model.*;

import javax.swing.*;

/** Standalone Swing harness for previewing {@link AdoptionPanel} with sample animals. */
public class AdoptionPanelTest {

    public static void main(String[] args) {

        // Create shared managers
        DatabaseManager.initializeDatabase();
        AnimalRegistry registry = new AnimalRegistry();
        AdoptionManager adoptionManager =
                new AdoptionManager(registry);

        // Register sample animals (ages in total months)
        Dog rex = new Dog(
                101, "Rex", 24, "German Shepherd",
                "Healthy", "Male", "Addis Ababa", true, true
        );

        Cat mimi = new Cat(
                102, "Mimi", 18, "Persian",
                "Healthy", "Female", "Adama", true, true
        );

        registry.registerAnimal(rex);
        registry.registerAnimal(mimi);

        // Register sample adopters with breed, special attribute, and month-based max age
        Adopter selam = new Adopter(
                adoptionManager.generateNextAdopterId(), "Selam Kebede",
                "selam@example.com", "0911000000", "Addis Ababa"
        );
        selam.setPreferredSpecies("Dog");
        selam.setPreferredBreed("German Shepherd");
        selam.setPreferredSpecialAttribute("Trained");
        selam.setPreferredAgeMax(36);
        adoptionManager.registerAdopter(selam);

        Adopter dawit = new Adopter(
                adoptionManager.generateNextAdopterId(), "Dawit Bekele",
                "dawit@example.com", "0922000000", "Adama"
        );
        dawit.setPreferredSpecies("Cat");
        dawit.setPreferredBreed("Persian");
        dawit.setPreferredSpecialAttribute("Indoor");
        dawit.setPreferredAgeMax(24);
        adoptionManager.registerAdopter(dawit);

        // Open the Swing adoption panel
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("PawCare - Adoption Test");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(1000, 650);
            frame.setLocationRelativeTo(null);

            frame.add(new AdoptionPanel(
                    adoptionManager,
                    registry
            ));

            frame.setVisible(true);
        });
    }
}
