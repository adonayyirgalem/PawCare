
package pawcare.model;

/** Shelter supply item with quantity and minimum-threshold low-stock tracking. */
public class ResourceItem {

    private String itemId;
    private String name;
    private String category;
    private int quantity;
    private int minThreshold;

    public ResourceItem(String itemId, String name, String category,
            int quantity, int minThreshold) {

        if (quantity < 0 || minThreshold < 0) {
            throw new IllegalArgumentException(
                    "Quantity and minimum threshold cannot be negative.");
        }

        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.minThreshold = minThreshold;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinThreshold() {
        return minThreshold;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative.");
        }

        this.quantity = quantity;
    }

    public void setMinThreshold(int minThreshold) {
        if (minThreshold < 0) {
            throw new IllegalArgumentException(
                    "Minimum threshold cannot be negative.");
        }

        this.minThreshold = minThreshold;
    }

    /** Returns {@code true} when quantity has reached or fallen below the minimum threshold. */
    public boolean isLowStock() {
        return quantity <= minThreshold;
    }
}
