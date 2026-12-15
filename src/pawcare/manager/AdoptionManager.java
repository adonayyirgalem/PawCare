package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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

    public Adopter findAdopter(String adopterId) {
        return adopters.get(adopterId);
    }

    public ArrayList<Adopter> getAllAdopters() {
        return new ArrayList<>(adopters.values());
    }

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

    public AdoptionApplication findApplication(String applicationId) {
        for (AdoptionApplication application : applications) {
            if (application.getApplicationId().equals(applicationId)) {
                return application;
            }
        }
        return null;
    }

    public ArrayList<AdoptionApplication> getAllApplications() {
        return new ArrayList<>(applications);
    }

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
            if (animal.getAge() > adopter.getPreferredAgeMax()) continue;

            boolean speciesMatches =
                    preferredSpecies == null
                    || preferredSpecies.equalsIgnoreCase("Any")
                    || (preferredSpecies.equalsIgnoreCase("Dog") && animal instanceof Dog)
                    || (preferredSpecies.equalsIgnoreCase("Cat") && animal instanceof Cat);

            if (speciesMatches) {
                matches.add(animal);
            }
        }
        return matches;
    }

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