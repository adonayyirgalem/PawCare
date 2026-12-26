package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

/**
 * Coordinates adopters, adoption applications, and preference-based animal matching.
 *
 * <p>Owns the adopter and application collections, enforces approval/rejection rules,
 * and keeps application status and animal availability in sync with SQLite.
 */
public class AdoptionManager {
    private final HashMap<String, Adopter> adopters = new HashMap<>();
    private final ArrayList<AdoptionApplication> applications = new ArrayList<>();
    private final AnimalRegistry animalRegistry;

    public AdoptionManager(AnimalRegistry animalRegistry) {
        if (animalRegistry == null) {
            throw new IllegalArgumentException("Animal registry cannot be null.");
        }
        this.animalRegistry = animalRegistry;
    }

    /** Rebuilds adopter and application collections from the SQLite database. */
    public void loadFromDatabase() {
        adopters.clear();
        applications.clear();
        for (Adopter adopter : DatabaseManager.loadAllAdopters()) {
            adopters.put(adopter.getAdopterId(), adopter);
        }
        applications.addAll(
            DatabaseManager.loadAllApplications(adopters, animalRegistry.getAnimalMap())
        );
    }

    /**
     * Generates the next adopter ID ({@code ADP-000001}, ...) from the maximum
     * numeric value of existing IDs, tolerating legacy non-prefixed IDs.
     */
    public String generateNextAdopterId() {
        return nextFormattedId("ADP", adopters.keySet());
    }

    /**
     * Generates the next application ID ({@code APP-000001}, ...) from the maximum
     * numeric value of existing IDs, tolerating legacy non-prefixed IDs.
     */
    public String generateNextApplicationId() {
        List<String> ids = new ArrayList<>();
        for (AdoptionApplication application : applications) {
            ids.add(application.getApplicationId());
        }
        return nextFormattedId("APP", ids);
    }

    /** Extracts trailing digits from a legacy ID, returning 0 when none are present. */
    private static int trailingNumber(String id) {
        if (id == null) {
            return 0;
        }
        String text = id.trim();
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) >= '0'
                && text.charAt(end - 1) <= '9') {
            end--;
        }
        if (end == text.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(text.substring(end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Returns the next unused prefixed ID based on max(existing numeric values) + 1. */
    private static String nextFormattedId(String prefix, Collection<String> existingIds) {
        int next = 1;
        for (String id : existingIds) {
            int value = trailingNumber(id);
            if (value >= next) {
                next = value + 1;
            }
        }
        String candidate;
        do {
            candidate = String.format("%s-%06d", prefix, next++);
        } while (existingIds.contains(candidate));
        return candidate;
    }

    /** Registers a new adopter with a unique, non-blank ID and persists it. */
    public boolean registerAdopter(Adopter adopter) {
        if (adopter == null || adopter.getAdopterId() == null
                || adopter.getAdopterId().trim().isEmpty()) {
            return false;
        }
        if (adopters.containsKey(adopter.getAdopterId())) {
            return false;
        }
        adopters.put(adopter.getAdopterId(), adopter);
        DatabaseManager.saveAdopter(adopter);
        return true;
    }

    /** Finds an adopter by ID, or {@code null} if absent. */
    public Adopter findAdopter(String adopterId) {
        return adopters.get(adopterId);
    }

    /** Returns a copy of all registered adopters. */
    public ArrayList<Adopter> getAllAdopters() {
        return new ArrayList<>(adopters.values());
    }

    /** Creates and persists a pending application for an available animal. */
    public AdoptionApplication createApplication(
            String applicationId, String adopterId, int animalId) {
        Adopter adopter = adopters.get(adopterId);
        Animal animal = animalRegistry.findById(animalId);

        if (applicationId == null || applicationId.trim().isEmpty()
                || adopter == null || animal == null) {
            return null;
        }

        for (AdoptionApplication app : applications) {
            if (app.getApplicationId().equals(applicationId)) {
                return null;
            }
        }

        if (!(animal instanceof Adoptable)
                || !((Adoptable) animal).isAvailableForAdoption()) {
            return null;
        }

        AdoptionApplication application =
                new AdoptionApplication(applicationId, adopter, animal);
        applications.add(application);
        DatabaseManager.saveApplication(application);
        return application;
    }

    /** Approves a pending application and marks the animal unavailable in memory and SQLite. */
    public boolean approveApplication(String applicationId) {
        AdoptionApplication application = findApplication(applicationId);
        if (application == null
                || application.getStatus() != AdoptionApplication.Status.PENDING) {
            return false;
        }

        Animal animal = application.getAnimal();
        if (!(animal instanceof Adoptable)
                || !((Adoptable) animal).isAvailableForAdoption()) {
            return false;
        }

        application.approveApplication();
        if (application.getStatus() == AdoptionApplication.Status.APPROVED) {
            DatabaseManager.updateApplicationStatus(applicationId, AdoptionApplication.Status.APPROVED);
            DatabaseManager.updateAnimalAvailability(animal.getId(), false);
            return true;
        }
        return false;
    }

    /** Rejects a pending application and persists the new status. */
    public boolean rejectApplication(String applicationId) {
        AdoptionApplication application = findApplication(applicationId);
        if (application == null
                || application.getStatus() != AdoptionApplication.Status.PENDING) {
            return false;
        }

        application.rejectApplication();
        if (application.getStatus() == AdoptionApplication.Status.REJECTED) {
            DatabaseManager.updateApplicationStatus(applicationId, AdoptionApplication.Status.REJECTED);
            return true;
        }
        return false;
    }

    /** Finds an application by ID, or {@code null} if absent. */
    public AdoptionApplication findApplication(String applicationId) {
        for (AdoptionApplication application : applications) {
            if (application.getApplicationId().equals(applicationId)) {
                return application;
            }
        }
        return null;
    }

    /** Returns a copy of all adoption applications. */
    public ArrayList<AdoptionApplication> getAllApplications() {
        return new ArrayList<>(applications);
    }

    /**
     * Lists available animals matching all of an adopter's preferences:
     * species, maximum age in months, breed, and species-specific special attribute.
     */
    public List<Animal> findMatchingAnimals(String adopterId) {
        Adopter adopter = adopters.get(adopterId);
        ArrayList<Animal> matches = new ArrayList<>();
        if (adopter == null) {
            return matches;
        }

        String preferredSpecies = adopter.getPreferredSpecies();
        for (Animal animal : animalRegistry.getAllAnimals()) {
            if (!(animal instanceof Adoptable)) continue;
            if (!((Adoptable) animal).isAvailableForAdoption()) continue;

            if (adopter.getPreferredAgeMax() != Integer.MAX_VALUE
                    && animal.getAgeInMonths() > adopter.getPreferredAgeMax()) {
                continue;
            }

            boolean speciesMatches = isAny(preferredSpecies)
                    || (preferredSpecies.equalsIgnoreCase("Dog") && animal instanceof Dog)
                    || (preferredSpecies.equalsIgnoreCase("Cat") && animal instanceof Cat);
            if (!speciesMatches) continue;

            String preferredBreed = adopter.getPreferredBreed();
            if (!isAny(preferredBreed)) {
                String breed = animal.getBreed();
                if (breed == null
                        || !breed.trim().equalsIgnoreCase(preferredBreed.trim())) {
                    continue;
                }
            }

            if (!matchesSpecialAttribute(
                    adopter.getPreferredSpecialAttribute(), animal)) {
                continue;
            }

            matches.add(animal);
        }
        return matches;
    }

    private static boolean isAny(String preference) {
        return preference == null || preference.trim().isEmpty()
                || preference.trim().equalsIgnoreCase("Any");
    }

    private static boolean matchesSpecialAttribute(String preference, Animal animal) {
        if (isAny(preference)) {
            return true;
        }
        String value = preference.trim();
        if (value.equalsIgnoreCase("Trained")) {
            return animal instanceof Dog && ((Dog) animal).isTrained();
        }
        if (value.equalsIgnoreCase("Untrained")) {
            return animal instanceof Dog && !((Dog) animal).isTrained();
        }
        if (value.equalsIgnoreCase("Indoor")) {
            return animal instanceof Cat && ((Cat) animal).isIndoor();
        }
        if (value.equalsIgnoreCase("Outdoor")) {
            return animal instanceof Cat && !((Cat) animal).isIndoor();
        }
        return false;
    }

    /** Counts applications still awaiting approval or rejection. */
    public int getPendingApplicationCount() {
        int count = 0;
        for (AdoptionApplication application : applications) {
            if (application.getStatus() == AdoptionApplication.Status.PENDING) {
                count++;
            }
        }
        return count;
    }
}