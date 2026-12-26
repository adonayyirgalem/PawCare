package pawcare.model;

import java.util.ArrayList;

/** Abstract base class for rescued animals; owns shared identity, health, and medical history state. */
public abstract class Animal {
    /** Standardized health status choices offered by the UI. */
    public static final String[] HEALTH_STATUS_OPTIONS = {"Healthy", "Needs Attention", "Injured", "Under Treatment", "Quarantined", "Recovered"};

    private int id;
    private String name;
    private int age;
    private String breed;
    private String healthStatus;
    private String gender;
    private String rescueLocation;
    private ArrayList<MedicalRecord> medicalRecords;

    public Animal(int id, String name, int age, String breed,
                  String healthStatus, String gender, String rescueLocation) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.breed = breed;
        this.healthStatus = healthStatus;
        this.gender = gender;
        this.rescueLocation = rescueLocation;
        this.medicalRecords = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getBreed() {
        return breed;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getRescueLocation() {
        return rescueLocation;
    }

    public void setRescueLocation(String rescueLocation) {
        this.rescueLocation = rescueLocation;
    }

    /** Appends a non-null medical record to this animal's history. */
    public void addMedicalRecord(MedicalRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("Medical record cannot be null.");
        }
        medicalRecords.add(record);
    }

    public ArrayList<MedicalRecord> getMedicalRecords() {
        return medicalRecords;
    }

    /** Returns the most recently added medical record, or {@code null} if none exist. */
    public MedicalRecord getLatestMedicalRecord() {
        if (medicalRecords.isEmpty()) {
            return null;
        }
        return medicalRecords.get(medicalRecords.size() - 1);
    }

    /** Formats this animal's complete medical history for display. */
    public String viewMedicalHistory() {
        StringBuilder history = new StringBuilder();
        history.append("Medical History of ").append(name)
               .append(" (ID: ").append(id).append(")\n");

        if (medicalRecords.isEmpty()) {
            history.append("No medical records available.");
        } else {
            for (MedicalRecord record : medicalRecords) {
                history.append("--------------------\n")
                       .append(record.toString()).append("\n");
            }
        }
        return history.toString();
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + getClass().getSimpleName() + ")";
    }

    public String displayInfo() {
        return "ID: " + id + " | Name: " + name
                + " | Age: " + age + " | Gender: " + gender
                + " | Breed: " + breed + " | Health: " + healthStatus
                + " | Rescue Location: " + rescueLocation;
    }

    public abstract void makeSound();

    public abstract void eat();
}