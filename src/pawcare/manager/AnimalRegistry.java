package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.Adoptable;
import pawcare.model.Animal;
import pawcare.model.MedicalRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnimalRegistry {
    private final Map<Integer, Animal> animalById = new HashMap<>();
    private final List<Animal> animalList = new ArrayList<>();

    public void loadFromDatabase() {
        animalById.clear();
        animalList.clear();
        for (Animal animal : DatabaseManager.loadAllAnimals()) {
            animalById.put(animal.getId(), animal);
            animalList.add(animal);
        }
    }

    public boolean registerAnimal(Animal animal) {
        if (animal == null || animalById.containsKey(animal.getId())) {
            return false;
        }
        animalById.put(animal.getId(), animal);
        animalList.add(animal);
        DatabaseManager.saveAnimal(animal);
        return true;
    }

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

    public boolean addMedicalRecord(int animalId, MedicalRecord record) {
        Animal animal = animalById.get(animalId);
        if (animal == null || record == null) {
            return false;
        }
        animal.addMedicalRecord(record);
        DatabaseManager.saveMedicalRecord(animalId, record);
        return true;
    }

    public Animal findById(int id) {
        return animalById.get(id);
    }

    public List<Animal> getAllAnimals() {
        return new ArrayList<>(animalList);
    }

    public Map<Integer, Animal> getAnimalMap() {
        return new HashMap<>(animalById);
    }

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

    public List<Animal> findByName(String name) {
        List<Animal> matchingAnimals = new ArrayList<>();
        for (Animal animal : animalList) {
            if (animal.getName().equalsIgnoreCase(name)) {
                matchingAnimals.add(animal);
            }
        }
        return matchingAnimals;
    }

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