
package pawcare.manager;

import pawcare.model.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdoptionManager {

    // Store adopters using their unique IDs
    private final HashMap<String, Adopter> adopters = new HashMap<>();

    // Store all adoption applications
    private final ArrayList<AdoptionApplication> applications = new ArrayList<>();

    // Existing animal registry
    private final AnimalRegistry animalRegistry;

    public AdoptionManager(AnimalRegistry animalRegistry) {
        if (animalRegistry == null) {
            throw new IllegalArgumentException("Animal registry cannot be null.");
        }
        this.animalRegistry = animalRegistry;
    }

    // 1. Register an adopter
    public boolean registerAdopter(Adopter adopter) {
        if (adopter == null || adopter.getAdopterId() == null
                || adopter.getAdopterId().trim().isEmpty()) {
            return false;
        }

        if (adopters.containsKey(adopter.getAdopterId())) {
            return false;
        }

        adopters.put(adopter.getAdopterId(), adopter);
        return true;
    }

    // 2. Find an adopter by ID
    public Adopter findAdopter(String adopterId) {
        return adopters.get(adopterId);
    }

    // 3. Get all registered adopters
    public ArrayList<Adopter> getAllAdopters() {
        return new ArrayList<>(adopters.values());
    }

    // 4. Create an adoption application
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
        return application;
    }

    // 5. Approve an application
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

        return application.getStatus() == AdoptionApplication.Status.APPROVED;
    }

    // 6. Reject an application
    public boolean rejectApplication(String applicationId) {
        AdoptionApplication application = findApplication(applicationId);

        if (application == null
                || application.getStatus() != AdoptionApplication.Status.PENDING) {
            return false;
        }

        application.rejectApplication();
        return application.getStatus() == AdoptionApplication.Status.REJECTED;
    }

    // 7. Find an application by ID
    public AdoptionApplication findApplication(String applicationId) {
        for (AdoptionApplication application : applications) {
            if (application.getApplicationId().equals(applicationId)) {
                return application;
            }
        }
        return null;
    }

    // 8. Get all applications
    public ArrayList<AdoptionApplication> getAllApplications() {
        return new ArrayList<>(applications);
    }

    // 9. Match available animals to adopter preferences
    public List<Animal> findMatchingAnimals(String adopterId) {
        Adopter adopter = adopters.get(adopterId);
        ArrayList<Animal> matches = new ArrayList<>();

        if (adopter == null) {
            return matches;
        }

        String preferredSpecies = adopter.getPreferredSpecies();

        for (Animal animal : animalRegistry.getAllAnimals()) {

            if (!(animal instanceof Adoptable)) {
                continue;
            }

            Adoptable adoptable = (Adoptable) animal;

            if (!adoptable.isAvailableForAdoption()) {
                continue;
            }

            if (animal.getAge() > adopter.getPreferredAgeMax()) {
                continue;
            }

            boolean speciesMatches =
                    preferredSpecies == null
                    || preferredSpecies.equalsIgnoreCase("Any")
                    || (preferredSpecies.equalsIgnoreCase("Dog")
                        && animal instanceof Dog)
                    || (preferredSpecies.equalsIgnoreCase("Cat")
                        && animal instanceof Cat);

            if (speciesMatches) {
                matches.add(animal);
            }
        }

        return matches;
    }

    // 10. Count pending applications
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
