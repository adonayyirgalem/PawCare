
package pawcare.ui;

import pawcare.manager.AdoptionManager;
import pawcare.manager.AnimalRegistry;
import pawcare.model.*;

import javax.swing.*;

/** Standalone Swing harness for previewing {@link AdoptionPanel} with sample animals. */
public class AdoptionPanelTest {

    public static void main(String[] args) {

        // Create shared managers
        AnimalRegistry registry = new AnimalRegistry();
        AdoptionManager adoptionManager =
                new AdoptionManager(registry);

        // Register sample animals
        Dog rex = new Dog(
                101, "Rex", 3, "German Shepherd",
                "Healthy", "Male", "Addis Ababa", true, true
        );

        Cat mimi = new Cat(
                102, "Mimi", 2, "Persian",
                "Healthy", "Female", "Adama", true, true
        );

        registry.registerAnimal(rex);
        registry.registerAnimal(mimi);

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
