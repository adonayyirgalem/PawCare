package pawcare.model;

import java.util.ArrayList;

/** Abstract base class for rescued animals; owns shared identity, health, and medical history state. */
public abstract class Animal {
    /** Standardized health status choices offered by the UI. */
    public static final String[] HEALTH_STATUS_OPTIONS = {"Healthy", "Needs Attention", "Injured", "Under Treatment", "Quarantined", "Recovered"};

    private int id;
    private String name;
    private int age; // Total months
    private String breed;
    private String healthStatus;
    private String gender;
    private String rescueLocation;
    private ArrayList<MedicalRecord> medicalRecords;

    public Animal(int id, String name, int age, String breed,
                  String healthStatus, String gender, String rescueLocation) {
        if (age < 0) {
            throw new IllegalArgumentException("Age in months cannot be negative.");
        }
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

    /** Formats a numeric animal ID as a 6-digit zero-padded identifier (e.g., ANM-000001). */
    public static String formatId(int id) {
        return String.format("ANM-%06d", id);
    }

    /** Returns this animal's formatted identifier. */
    public String getFormattedId() {
        return formatId(id);
    }

    /**
     * Parses either a formatted ID (case-insensitive {@code ANM-} prefix) or a plain
     * numeric string back to its underlying integer ID.
     *
     * @throws IllegalArgumentException if the text is not a valid animal ID
     */
    public static int parseFormattedId(String idText) {
        if (idText == null) {
            throw new IllegalArgumentException("Animal ID cannot be null.");
        }
        String text = idText.trim();
        if (text.matches("(?i)^ANM-(\\d+)$")) {
            text = text.substring(4);
        }
        if (!text.matches("\\d+")) {
            throw new IllegalArgumentException("Invalid animal ID: " + idText);
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid animal ID: " + idText, e);
        }
    }

    public String getName() {
        return name;
    }

    /** Returns the animal's age in total months. */
    public int getAge() {
        return age;
    }

    public int getAgeInMonths() {
        return age;
    }

    public int getAgeYears() {
        return age / 12;
    }

    public int getAgeRemainingMonths() {
        return age % 12;
    }

    /** Formats a total-month age into a human-readable years/months label. */
    public static String formatAge(int totalMonths) {
        if (totalMonths < 0) {
            throw new IllegalArgumentException("Age in months cannot be negative.");
        }
        if (totalMonths == 0) {
            return "< 1 mo";
        }
        int y = totalMonths / 12;
        int m = totalMonths % 12;
        String years = y == 1 ? "1 yr" : y + " yrs";
        String months = m == 1 ? "1 mo" : m + " mos";
        if (y == 0) {
            return months;
        }
        if (m == 0) {
            return years;
        }
        return years + " " + months;
    }

    public String getFormattedAge() {
        return formatAge(age);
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
               .append(" (ID: ").append(getFormattedId()).append(")\n");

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
        return getFormattedId() + " - " + name
                + " (" + getClass().getSimpleName() + ")";
    }

    public String displayInfo() {
        return "ID: " + id + " | Name: " + name
                + " | Age: " + getFormattedAge() + " | Gender: " + gender
                + " | Breed: " + breed + " | Health: " + healthStatus
                + " | Rescue Location: " + rescueLocation;
    }

    public abstract void makeSound();

    public abstract void eat();
}