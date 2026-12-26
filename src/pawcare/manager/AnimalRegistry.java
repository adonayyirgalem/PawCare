package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.Adoptable;
import pawcare.model.Animal;
import pawcare.model.Cat;
import pawcare.model.Dog;
import pawcare.model.MedicalRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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

    /**
     * Generates the next numeric animal ID as {@code max(existing IDs) + 1},
     * starting at 1 and never colliding with an existing ID.
     */
    public int generateNextAnimalId() {
        int next = 1;
        for (int id : animalById.keySet()) {
            if (id >= next) {
                next = id + 1;
            }
        }
        while (animalById.containsKey(next)) {
            next++;
        }
        return next;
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

    /**
     * Searches registered animals by case-insensitive name substring and inclusive
     * age bounds in total months. Null query or bounds mean "no constraint".
     */
    public List<Animal> searchAnimals(
            String nameQuery, Integer minAgeMonths, Integer maxAgeMonths) {
        List<Animal> matches = new ArrayList<>();
        String query = nameQuery == null ? null : nameQuery.trim().toLowerCase();
        for (Animal animal : animalList) {
            if (query != null && !query.isEmpty()
                    && (animal.getName() == null
                        || !animal.getName().toLowerCase().contains(query))) {
                continue;
            }
            if (minAgeMonths != null && animal.getAgeInMonths() < minAgeMonths) {
                continue;
            }
            if (maxAgeMonths != null && animal.getAgeInMonths() > maxAgeMonths) {
                continue;
            }
            matches.add(animal);
        }
        return matches;
    }

    /**
     * Returns the distinct registered breeds for the given species, sorted alphabetically
     * (case-insensitive) while keeping the first trimmed capitalization of each breed.
     */
    public List<String> getRegisteredBreeds(String species) {
        Map<String, String> breedsByKey =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        boolean anySpecies = species == null || species.isBlank()
                || species.equalsIgnoreCase("Any");
        for (Animal animal : animalList) {
            if (!anySpecies
                    && !(species.equalsIgnoreCase("Dog") && animal instanceof Dog)
                    && !(species.equalsIgnoreCase("Cat") && animal instanceof Cat)) {
                continue;
            }
            String breed = animal.getBreed() == null ? null : animal.getBreed().trim();
            if (breed != null && !breed.isEmpty()) {
                breedsByKey.putIfAbsent(breed, breed);
            }
        }
        return new ArrayList<>(breedsByKey.values());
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