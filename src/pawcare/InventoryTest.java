
package pawcare;

import pawcare.model.ResourceItem;
import pawcare.manager.InventoryManager;

/** Console verification of resource inventory, low-stock alerts, and shelter capacity limits. */
public class InventoryTest {

    public static void main(String[] args) {

        InventoryManager manager = new InventoryManager(20);

        ResourceItem dogFood = new ResourceItem(
                "R001", "Dog Food", "Food", 20, 5);

        ResourceItem medicine = new ResourceItem(
                "R002", "Medicine", "Medical", 3, 5);

        manager.addItem(dogFood);
        manager.addItem(medicine);
        // Test finding an item
        System.out.println("\n--- Find Item ---");
        ResourceItem found = manager.findItem("R001");

        if (found != null) {
            System.out.println("Found: " + found.getName());
        }

        // Test updating quantity
        manager.updateQuantity("R002", 10);
        System.out.println("Updated medicine quantity: "
                + manager.findItem("R002").getQuantity());

        // Test removing an item
        manager.removeItem("R001");
        System.out.println("Remaining items: " + manager.getAllItems().size());

        System.out.println("--- All Inventory Items ---");

        for (ResourceItem item : manager.getAllItems()) {
            System.out.println(
                    item.getName() + ": " + item.getQuantity());
        }

        System.out.println("\n--- Low Stock Alerts ---");

        for (ResourceItem item : manager.getLowStockItems()) {
            System.out.println(item.getName() + " is low on stock!");
        }

        System.out.println("\n--- Shelter Capacity ---");

        manager.addAnimalToShelter();
        manager.addAnimalToShelter();

        System.out.println("Current occupancy: "
                + manager.getCurrentOccupancy());

        System.out.println("Shelter capacity: "
                + manager.getShelterCapacity());

        // Test shelter capacity limit
        System.out.println("\n--- Capacity Limit Test ---");

        for (int i = 0; i < 19; i++) {
            manager.addAnimalToShelter();
        }

        System.out.println("Current occupancy: "
                + manager.getCurrentOccupancy());

        System.out.println("Is shelter full? "
                + manager.isShelterFull());

        System.out.println("Can add another animal? "
                + manager.addAnimalToShelter());
    }
}
