package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.Adoptable;
import pawcare.model.Animal;
import pawcare.model.MedicalRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory registry of rescued animals indexed by ID, backed by SQLite persistence.
 *
 * <p>Coordinates a {@code HashMap<Integer, Animal>} for fast lookups alongside an
 * ordered {@code ArrayList<Animal>}, delegating saves and deletes to {@link pawcare.db.DatabaseManager}.
 */
public class AnimalRegistry {
    private final Map<Integer, Animal> animalById = new HashMap<>();
    private final List<Animal> animalList = new ArrayList<>();

    /** Rebuilds the in-memory registry from the SQLite database. */
    public void loadFromDatabase() {
        animalById.clear();
        animalList.clear();
        for (Animal animal : DatabaseManager.loadAllAnimals()) {
            animalById.put(animal.getId(), animal);
            animalList.add(animal);
        }
    }

    /** Registers a new animal with a unique ID and persists it. */
    public boolean registerAnimal(Animal animal) {
        if (animal == null || animalById.containsKey(animal.getId())) {
            return false;
        }
        animalById.put(animal.getId(), animal);
        animalList.add(animal);
        DatabaseManager.saveAnimal(animal);
        return true;
    }

    /** Updates an animal's health status and persists the change. */
    public boolean updateHealthStatus(int animalId, String newHealthStatus) {
        if (newHealthStatus == null || newHealthStatus.trim().isEmpty()) {
            return false;
        }

        Animal animal = animalById.get(animalId);
        if (animal == null) {
            return false;
        }

        animal.setHealthStatus(newHealthStatus.trim());
        DatabaseManager.saveAnimal(animal);
        return true;
    }

    /** Appends a medical record to an animal's history and persists it. */
    public boolean addMedicalRecord(int animalId, MedicalRecord record) {
        Animal animal = animalById.get(animalId);
        if (animal == null || record == null) {
            return false;
        }
        animal.addMedicalRecord(record);
        DatabaseManager.saveMedicalRecord(animalId, record);
        return true;
    }

    /** Finds a registered animal by its ID, or {@code null} if absent. */
    public Animal findById(int id) {
        return animalById.get(id);
    }

    /** Returns a copy of all registered animals in registration order. */
    public List<Animal> getAllAnimals() {
        return new ArrayList<>(animalList);
    }

    /** Returns a copy of the ID-to-animal lookup map. */
    public Map<Integer, Animal> getAnimalMap() {
        return new HashMap<>(animalById);
    }

    /** Removes an animal from memory and the database by ID. */
    public boolean removeById(int id) {
        Animal removed = animalById.remove(id);
        if (removed == null) {
            return false;
        }
        boolean deleted = animalList.remove(removed);
        if (deleted) {
            DatabaseManager.deleteAnimal(id);
        }
        return deleted;
    }

    /** Finds all animals whose name matches exactly (case-insensitive). */
    public List<Animal> findByName(String name) {
        List<Animal> matchingAnimals = new ArrayList<>();
        for (Animal animal : animalList) {
            if (animal.getName().equalsIgnoreCase(name)) {
                matchingAnimals.add(animal);
            }
        }
        return matchingAnimals;
    }

    /** Counts adoptable animals whose availability matches {@code available}. */
    public int countByAvailability(boolean available) {
        int count = 0;
        for (Animal animal : animalList) {
            if (animal instanceof Adoptable) {
                Adoptable adoptableAnimal = (Adoptable) animal;
                if (adoptableAnimal.isAvailableForAdoption() == available) {
                    count++;
                }
            }
        }
        return count;
    }
}