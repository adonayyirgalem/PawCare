
package pawcare.manager;

import pawcare.model.*;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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

    // 1. Total number of rescued animals
    public int getTotalRescuedAnimals() {
        return animalRegistry.getAllAnimals().size();
    }

    // 2. Available animals
    public int getAvailableAnimals() {
        return animalRegistry.countByAvailability(true);
    }

    // 3. Adopted or unavailable animals
    public int getAdoptedAnimals() {
        return animalRegistry.countByAvailability(false);
    }

    // 4. Pending adoption applications
    public int getPendingApplications() {
        return adoptionManager.getPendingApplicationCount();
    }

    // 5. Current shelter occupancy
    public int getCurrentOccupancy() {
        return inventoryManager.getCurrentOccupancy();
    }

    // 6. Shelter capacity
    public int getShelterCapacity() {
        return inventoryManager.getShelterCapacity();
    }

    // 7. Shelter occupancy percentage
    public double getOccupancyPercentage() {
        int capacity = getShelterCapacity();

        if (capacity <= 0) {
            return 0.0;
        }

        return (getCurrentOccupancy() * 100.0) / capacity;
    }

    // 8. Low-stock inventory items
    public ArrayList<ResourceItem> getLowStockItems() {
        return inventoryManager.getLowStockItems();
    }

    // 9. Generate animal summary
    public String generateAnimalReport() {
        return "\n===== ANIMAL REPORT =====\n"
                + "Total rescued animals: " + getTotalRescuedAnimals()
                + "\nAvailable animals: " + getAvailableAnimals()
                + "\nAdopted/unavailable animals: " + getAdoptedAnimals();
    }

    // 10. Generate adoption summary
    public String generateAdoptionReport() {
        return "\n===== ADOPTION REPORT =====\n"
                + "Total applications: "
                + adoptionManager.getAllApplications().size()
                + "\nPending applications: " + getPendingApplications();
    }

    // 11. Generate shelter occupancy summary
    public String generateOccupancyReport() {
        return "\n===== SHELTER OCCUPANCY REPORT =====\n"
                + "Current occupancy: " + getCurrentOccupancy()
                + "\nShelter capacity: " + getShelterCapacity()
                + "\nOccupancy percentage: "
                + String.format("%.2f%%", getOccupancyPercentage());
    }

    // 12. Generate low-stock summary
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

    // 13. Generate complete shelter report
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
