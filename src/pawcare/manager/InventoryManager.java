package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.ResourceItem;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Manages shelter supplies, low-stock tracking, and shelter capacity/occupancy.
 *
 * <p>Stores {@link pawcare.model.ResourceItem} instances in an ID-keyed map, caches
 * the low-stock subset, and persists inventory changes through {@link pawcare.db.DatabaseManager}.
 */
public class InventoryManager {
    private final HashMap<String, ResourceItem> inventory;
    private final ArrayList<ResourceItem> lowStockItems;
    private int shelterCapacity;
    private int currentOccupancy;

    public InventoryManager(int shelterCapacity) {
        if (shelterCapacity < 0) {
            throw new IllegalArgumentException("Shelter capacity cannot be negative.");
        }
        this.inventory = new HashMap<>();
        this.lowStockItems = new ArrayList<>();
        this.shelterCapacity = shelterCapacity;
        this.currentOccupancy = 0;
    }

    /** Loads all resource items and refreshes the cached low-stock list. */
    public void loadFromDatabase() {
        inventory.clear();
        for (ResourceItem item : DatabaseManager.loadAllResources()) {
            inventory.put(item.getItemId(), item);
        }
        updateLowStockItems();
    }

    /** Adds or replaces a resource item by ID and persists it. */
    public void addItem(ResourceItem item) {
        inventory.put(item.getItemId(), item);
        updateLowStockItems();
        DatabaseManager.saveResourceItem(item);
    }

    /** Finds a resource item by ID, or {@code null} if absent. */
    public ResourceItem findItem(String itemId) {
        return inventory.get(itemId);
    }

    /** Removes a resource item from memory and the database by ID. */
    public void removeItem(String itemId) {
        if (inventory.remove(itemId) != null) {
            updateLowStockItems();
            DatabaseManager.deleteResourceItem(itemId);
        }
    }

    /** Updates an item's quantity and persists the change, refreshing low-stock alerts. */
    public void updateQuantity(String itemId, int quantity) {
        ResourceItem item = inventory.get(itemId);
        if (item != null) {
            item.setQuantity(quantity);
            updateLowStockItems();
            DatabaseManager.saveResourceItem(item);
        }
    }

    /** Returns a copy of all resource items. */
    public ArrayList<ResourceItem> getAllItems() {
        return new ArrayList<>(inventory.values());
    }

    /** Returns a copy of the items currently at or below their minimum threshold. */
    public ArrayList<ResourceItem> getLowStockItems() {
        updateLowStockItems();
        return new ArrayList<>(lowStockItems);
    }

    /** Rebuilds the cached low-stock subset from the current inventory. */
    private void updateLowStockItems() {
        lowStockItems.clear();
        for (ResourceItem item : inventory.values()) {
            if (item.isLowStock()) {
                lowStockItems.add(item);
            }
        }
    }

    /** Increments occupancy if shelter capacity allows, returning whether it succeeded. */
    public boolean addAnimalToShelter() {
        if (currentOccupancy < shelterCapacity) {
            currentOccupancy++;
            return true;
        }
        return false;
    }

    /** Decrements occupancy, never going below zero. */
    public void removeAnimalFromShelter() {
        if (currentOccupancy > 0) {
            currentOccupancy--;
        }
    }

    /** Sets occupancy, clamping it to the range between zero and shelter capacity. */
    public void setCurrentOccupancy(int occupancy) {
        this.currentOccupancy = Math.max(0, Math.min(occupancy, shelterCapacity));
    }

    public int getCurrentOccupancy() {
        return currentOccupancy;
    }

    public int getShelterCapacity() {
        return shelterCapacity;
    }

    /** Returns {@code true} when occupancy has reached shelter capacity. */
    public boolean isShelterFull() {
        return currentOccupancy >= shelterCapacity;
    }
}