
package pawcare.manager;

import pawcare.model.*;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Aggregates shelter metrics from the managers and formats human-readable reports.
 *
 * <p>A read-only reporting facade over {@link AnimalRegistry}, {@link AdoptionManager},
 * and {@link InventoryManager}, used by the dashboard and the full-report dialog.
 */
public class ReportGenerator {

    private final AnimalRegistry animalRegistry;
    private final AdoptionManager adoptionManager;
    private final InventoryManager inventoryManager;

    public ReportGenerator(
            AnimalRegistry animalRegistry,
            AdoptionManager adoptionManager,
            InventoryManager inventoryManager) {

        if (animalRegistry == null || adoptionManager == null
                || inventoryManager == null) {
            throw new IllegalArgumentException(
                    "Managers cannot be null.");
        }

        this.animalRegistry = animalRegistry;
        this.adoptionManager = adoptionManager;
        this.inventoryManager = inventoryManager;
    }

    /** Returns the total number of rescued animals on record. */
    public int getTotalRescuedAnimals() {
        return animalRegistry.getAllAnimals().size();
    }

    /** Returns the number of animals currently available for adoption. */
    public int getAvailableAnimals() {
        return animalRegistry.countByAvailability(true);
    }

    /** Returns the number of adopted or otherwise unavailable animals. */
    public int getAdoptedAnimals() {
        return animalRegistry.countByAvailability(false);
    }

    /** Returns the number of adoption applications awaiting a decision. */
    public int getPendingApplications() {
        return adoptionManager.getPendingApplicationCount();
    }

    /** Returns the current shelter occupancy count. */
    public int getCurrentOccupancy() {
        return inventoryManager.getCurrentOccupancy();
    }

    /** Returns the shelter's maximum capacity. */
    public int getShelterCapacity() {
        return inventoryManager.getShelterCapacity();
    }

    /** Returns occupancy as a percentage of capacity (0 when capacity is not positive). */
    public double getOccupancyPercentage() {
        int capacity = getShelterCapacity();

        if (capacity <= 0) {
            return 0.0;
        }

        return (getCurrentOccupancy() * 100.0) / capacity;
    }

    /** Returns the resource items currently at or below their minimum threshold. */
    public ArrayList<ResourceItem> getLowStockItems() {
        return inventoryManager.getLowStockItems();
    }

    /** Formats a summary of rescued, available, and adopted animals. */
    public String generateAnimalReport() {
        return "\n===== ANIMAL REPORT =====\n"
                + "Total rescued animals: " + getTotalRescuedAnimals()
                + "\nAvailable animals: " + getAvailableAnimals()
                + "\nAdopted/unavailable animals: " + getAdoptedAnimals();
    }

    /** Formats a summary of total and pending adoption applications. */
    public String generateAdoptionReport() {
        return "\n===== ADOPTION REPORT =====\n"
                + "Total applications: "
                + adoptionManager.getAllApplications().size()
                + "\nPending applications: " + getPendingApplications();
    }

    /** Formats a summary of shelter occupancy and capacity. */
    public String generateOccupancyReport() {
        return "\n===== SHELTER OCCUPANCY REPORT =====\n"
                + "Current occupancy: " + getCurrentOccupancy()
                + "\nShelter capacity: " + getShelterCapacity()
                + "\nOccupancy percentage: "
                + String.format("%.2f%%", getOccupancyPercentage());
    }

    /** Formats a list of low-stock resource items. */
    public String generateLowStockReport() {
        StringBuilder report = new StringBuilder();

        report.append("\n===== LOW STOCK REPORT =====\n");

        ArrayList<ResourceItem> lowStockItems = getLowStockItems();

        if (lowStockItems == null || lowStockItems.isEmpty()) {
            report.append("No low-stock items.");
        } else {
            for (ResourceItem item : lowStockItems) {
                report.append("\nItem: ")
                        .append(item.getName())
                        .append(" | Quantity: ")
                        .append(item.getQuantity())
                        .append(" | Minimum threshold: ")
                        .append(item.getMinThreshold());
            }
        }

        return report.toString();
    }

    /** Combines all report sections with a generation date into one shelter report. */
    public String generateFullReport() {

        String reportDate = LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd MMMM yyyy")
        );

        return "========================================\n"
                + "          PAWCARE SHELTER REPORT\n"
                + "========================================\n"
                + "Generated on: " + reportDate
                + "\n"
                + generateAnimalReport()
                + "\n"
                + generateAdoptionReport()
                + "\n"
                + generateOccupancyReport()
                + "\n"
                + generateLowStockReport()
                + "\n\n========================================\n"
                + "             END OF REPORT\n"
                + "========================================";
    }
}
