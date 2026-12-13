
package pawcare.manager;

import java.util.HashMap;
import java.util.ArrayList;
import pawcare.model.ResourceItem;

public class InventoryManager {

    private HashMap<String, ResourceItem> inventory;
    private ArrayList<ResourceItem> lowStockItems;

    private int shelterCapacity;
    private int currentOccupancy;

    public InventoryManager(int shelterCapacity) {
        if (shelterCapacity < 0) {
            throw new IllegalArgumentException(
                    "Shelter capacity cannot be negative.");
        }

        this.inventory = new HashMap<>();
        this.lowStockItems = new ArrayList<>();
        this.shelterCapacity = shelterCapacity;
        this.currentOccupancy = 0;
    }

    public void addItem(ResourceItem item) {
        inventory.put(item.getItemId(), item);
        updateLowStockItems();
    }

    public ResourceItem findItem(String itemId) {
        return inventory.get(itemId);
    }

    public void removeItem(String itemId) {
        inventory.remove(itemId);
        updateLowStockItems();
    }

    public void updateQuantity(String itemId, int quantity) {
        ResourceItem item = inventory.get(itemId);

        if (item != null) {
            item.setQuantity(quantity);
            updateLowStockItems();
        }
    }

    public ArrayList<ResourceItem> getAllItems() {
        return new ArrayList<>(inventory.values());
    }

    public ArrayList<ResourceItem> getLowStockItems() {
        updateLowStockItems();
        return new ArrayList<>(lowStockItems);
    }

    private void updateLowStockItems() {
        lowStockItems.clear();

        for (ResourceItem item : inventory.values()) {
            if (item.isLowStock()) {
                lowStockItems.add(item);
            }
        }
    }

    public boolean addAnimalToShelter() {
        if (currentOccupancy < shelterCapacity) {
            currentOccupancy++;
            return true;
        }

        return false;
    }

    public void removeAnimalFromShelter() {
        if (currentOccupancy > 0) {
            currentOccupancy--;
        }
    }

    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    public int getShelterCapacity() {
        return shelterCapacity;
    }

    public boolean isShelterFull() {
        return currentOccupancy >= shelterCapacity;
    }
}
