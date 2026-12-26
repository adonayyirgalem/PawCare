package pawcare.db;

import pawcare.model.*;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * SQLite persistence layer for PawCare, using the Xerial {@code sqlite-jdbc} driver.
 *
 * <p>Manages a 7-table relational schema ({@code animals}, {@code medical_records},
 * {@code adopters}, {@code adoption_applications}, {@code volunteers},
 * {@code shelter_tasks}, and {@code resources}) in {@code data/pawcare.db}.
 * Every connection enables {@code PRAGMA foreign_keys = ON} so SQLite enforces
 * the declared foreign keys and cascading deletes.
 */
public class DatabaseManager {
    private static final String DB_FOLDER = "data";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FOLDER + "/pawcare.db";

    /** Opens a connection to {@code data/pawcare.db} with foreign-key enforcement enabled. */
    public static Connection getConnection() throws SQLException {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            // SQLite defaults foreign keys to OFF; enable them on every connection.
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /** Creates all seven schema tables if they do not already exist. */
    public static void initializeDatabase() {
        String[] tableStatements = {
            """
            CREATE TABLE IF NOT EXISTS animals (
                id INTEGER PRIMARY KEY,
                species TEXT NOT NULL,
                name TEXT NOT NULL,
                age INTEGER NOT NULL, -- stored in total months
                breed TEXT NOT NULL,
                gender TEXT,
                rescue_location TEXT,
                health_status TEXT NOT NULL,
                available_for_adoption INTEGER NOT NULL,
                trained INTEGER,
                indoor INTEGER
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS medical_records (
                record_id INTEGER PRIMARY KEY AUTOINCREMENT,
                animal_id INTEGER NOT NULL,
                vaccination TEXT NOT NULL,
                diagnosis TEXT NOT NULL,
                treatment TEXT NOT NULL,
                appointment_date TEXT NOT NULL,
                FOREIGN KEY (animal_id) REFERENCES animals(id) ON DELETE CASCADE
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS adopters (
                adopter_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                phone_number TEXT NOT NULL,
                address TEXT NOT NULL,
                preferred_species TEXT,
                preferred_age_max INTEGER, -- stored in total months; NULL/MAX_VALUE means Any
                preferred_breed TEXT DEFAULT 'Any',
                preferred_special_attribute TEXT DEFAULT 'Any'
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS adoption_applications (
                application_id TEXT PRIMARY KEY,
                adopter_id TEXT NOT NULL,
                animal_id INTEGER NOT NULL,
                application_date TEXT NOT NULL,
                status TEXT NOT NULL,
                FOREIGN KEY (adopter_id) REFERENCES adopters(adopter_id),
                FOREIGN KEY (animal_id) REFERENCES animals(id)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS volunteers (
                volunteer_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                phone TEXT NOT NULL,
                skills TEXT,
                availability TEXT
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS shelter_tasks (
                task_id TEXT PRIMARY KEY,
                volunteer_id TEXT,
                description TEXT NOT NULL,
                scheduled_date TEXT NOT NULL,
                completed INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (volunteer_id) REFERENCES volunteers(volunteer_id)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS resources (
                item_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                min_threshold INTEGER NOT NULL
            );
            """
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String sql : tableStatements) {
                stmt.execute(sql);
            }

            // Migrate existing local databases that predate the rich adopter preference columns.
            Set<String> adopterColumns = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(adopters);")) {
                while (rs.next()) {
                    adopterColumns.add(rs.getString("name"));
                }
            }
            if (!adopterColumns.contains("preferred_breed")) {
                stmt.execute("ALTER TABLE adopters ADD COLUMN preferred_breed TEXT DEFAULT 'Any';");
            }
            if (!adopterColumns.contains("preferred_special_attribute")) {
                stmt.execute("ALTER TABLE adopters ADD COLUMN preferred_special_attribute TEXT DEFAULT 'Any';");
            }
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    // ==================== ANIMALS & MEDICAL RECORDS ====================

    /** Inserts or replaces an animal and its species-specific attributes by ID. */
    public static void saveAnimal(Animal animal) {
        // INSERT OR REPLACE upserts by primary key; declared foreign keys are enforced via PRAGMA.
        String sql = """
            INSERT OR REPLACE INTO animals
            (id, species, name, age, breed, gender, rescue_location, health_status, available_for_adoption, trained, indoor)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
            """;

        boolean isDog = animal instanceof Dog;
        String species = isDog ? "Dog" : (animal instanceof Cat ? "Cat" : "Other");
        boolean available = (animal instanceof Adoptable) && ((Adoptable) animal).isAvailableForAdoption();
        // Species-specific columns stay NULL for the other species.
        Integer trained = isDog ? (((Dog) animal).isTrained() ? 1 : 0) : null;
        Integer indoor = (animal instanceof Cat) ? (((Cat) animal).isIndoor() ? 1 : 0) : null;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animal.getId());
            ps.setString(2, species);
            ps.setString(3, animal.getName());
            ps.setInt(4, animal.getAge());
            ps.setString(5, animal.getBreed());
            ps.setString(6, animal.getGender());
            ps.setString(7, animal.getRescueLocation());
            ps.setString(8, animal.getHealthStatus());
            ps.setInt(9, available ? 1 : 0);
            if (trained != null) ps.setInt(10, trained); else ps.setNull(10, Types.INTEGER);
            if (indoor != null) ps.setInt(11, indoor); else ps.setNull(11, Types.INTEGER);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving animal: " + e.getMessage());
        }
    }

    /** Updates the adoption-availability flag for a single animal. */
    public static void updateAnimalAvailability(int animalId, boolean available) {
        String sql = "UPDATE animals SET available_for_adoption = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, available ? 1 : 0);
            ps.setInt(2, animalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating animal availability: " + e.getMessage());
        }
    }

    /** Deletes an animal; cascading deletes remove its medical records. */
    public static void deleteAnimal(int animalId) {
        String sql = "DELETE FROM animals WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting animal: " + e.getMessage());
        }
    }

    /** Saves a medical record linked to the given animal ID. */
    public static void saveMedicalRecord(int animalId, MedicalRecord record) {
        String sql = """
            INSERT INTO medical_records (animal_id, vaccination, diagnosis, treatment, appointment_date)
            VALUES (?, ?, ?, ?, ?);
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, animalId);
            ps.setString(2, record.getVaccination());
            ps.setString(3, record.getDiagnosis());
            ps.setString(4, record.getTreatment());
            ps.setString(5, record.getAppointmentDate().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving medical record: " + e.getMessage());
        }
    }

    /** Loads all animals and attaches each one's medical records in record order. */
    public static List<Animal> loadAllAnimals() {
        List<Animal> animals = new ArrayList<>();
        String animalSql = "SELECT * FROM animals;";
        String medSql = "SELECT vaccination, diagnosis, treatment, appointment_date FROM medical_records WHERE animal_id = ? ORDER BY record_id ASC;";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(animalSql);
             PreparedStatement medPs = conn.prepareStatement(medSql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String species = rs.getString("species");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String breed = rs.getString("breed");
                String gender = rs.getString("gender");
                String rescueLocation = rs.getString("rescue_location");
                String healthStatus = rs.getString("health_status");
                boolean available = rs.getInt("available_for_adoption") == 1;

                Animal animal;
                if ("Cat".equalsIgnoreCase(species)) {
                    boolean indoor = rs.getInt("indoor") == 1;
                    animal = new Cat(id, name, age, breed, healthStatus, gender, rescueLocation, indoor, available);
                } else {
                    boolean trained = rs.getInt("trained") == 1;
                    animal = new Dog(id, name, age, breed, healthStatus, gender, rescueLocation, trained, available);
                }

                medPs.setInt(1, id);
                try (ResultSet medRs = medPs.executeQuery()) {
                    while (medRs.next()) {
                        MedicalRecord rec = new MedicalRecord(
                            medRs.getString("vaccination"),
                            medRs.getString("diagnosis"),
                            medRs.getString("treatment"),
                            LocalDate.parse(medRs.getString("appointment_date"))
                        );
                        animal.addMedicalRecord(rec);
                    }
                }
                animals.add(animal);
            }
        } catch (SQLException e) {
            System.err.println("Error loading animals: " + e.getMessage());
        }
        return animals;
    }

    // ==================== ADOPTERS & APPLICATIONS ====================

    /** Inserts or replaces an adopter and their adoption preferences by ID. */
    public static void saveAdopter(Adopter adopter) {
        String sql = """
            INSERT OR REPLACE INTO adopters
            (adopter_id, name, email, phone_number, address, preferred_species,
             preferred_age_max, preferred_breed, preferred_special_attribute)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, adopter.getAdopterId());
            ps.setString(2, adopter.getName());
            ps.setString(3, adopter.getEmail());
            ps.setString(4, adopter.getPhoneNumber());
            ps.setString(5, adopter.getAddress());
            ps.setString(6, adopter.getPreferredSpecies());
            ps.setInt(7, adopter.getPreferredAgeMax());
            ps.setString(8, adopter.getPreferredBreed());
            ps.setString(9, adopter.getPreferredSpecialAttribute());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving adopter: " + e.getMessage());
        }
    }

    /** Loads all registered adopters, including their species, breed, special-attribute, and age preferences. */
    public static List<Adopter> loadAllAdopters() {
        List<Adopter> adopters = new ArrayList<>();
        String sql = "SELECT * FROM adopters;";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String adopterId = rs.getString("adopter_id");
                try {
                    Adopter adopter = new Adopter(
                        adopterId,
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_number"),
                        rs.getString("address")
                    );
                    String prefSpecies = rs.getString("preferred_species");
                    if (prefSpecies != null) adopter.setPreferredSpecies(prefSpecies);
                    int prefAge = rs.getInt("preferred_age_max");
                    if (!rs.wasNull() && prefAge >= 0) adopter.setPreferredAgeMax(prefAge);
                    adopter.setPreferredBreed(rs.getString("preferred_breed"));
                    adopter.setPreferredSpecialAttribute(rs.getString("preferred_special_attribute"));
                    adopters.add(adopter);
                } catch (IllegalArgumentException e) {
                    // Skip legacy rows with invalid phone numbers without aborting the load.
                    System.err.println(
                        "Skipping adopter '" + adopterId + "': " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading adopters: " + e.getMessage());
        }
        return adopters;
    }

    /** Inserts or replaces an adoption application by application ID. */
    public static void saveApplication(AdoptionApplication app) {
        String sql = """
            INSERT OR REPLACE INTO adoption_applications
            (application_id, adopter_id, animal_id, application_date, status)
            VALUES (?, ?, ?, ?, ?);
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, app.getApplicationId());
            ps.setString(2, app.getAdopter().getAdopterId());
            ps.setInt(3, app.getAnimal().getId());
            ps.setString(4, app.getApplicationDate().toString());
            ps.setString(5, app.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving application: " + e.getMessage());
        }
    }

    /** Updates the status of a stored adoption application. */
    public static void updateApplicationStatus(String applicationId, AdoptionApplication.Status status) {
        String sql = "UPDATE adoption_applications SET status = ? WHERE application_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, applicationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating application status: " + e.getMessage());
        }
    }

    /** Reconstructs applications by resolving their adopter and animal foreign keys via ID maps. */
    public static List<AdoptionApplication> loadAllApplications(
            Map<String, Adopter> adoptersById, Map<Integer, Animal> animalsById) {
        List<AdoptionApplication> apps = new ArrayList<>();
        String sql = "SELECT * FROM adoption_applications;";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Adopter adopter = adoptersById.get(rs.getString("adopter_id"));
                Animal animal = animalsById.get(rs.getInt("animal_id"));
                if (adopter != null && animal != null) {
                    LocalDate applicationDate = LocalDate.parse(rs.getString("application_date"));
                    AdoptionApplication.Status status =
                        AdoptionApplication.Status.valueOf(rs.getString("status"));
                    AdoptionApplication app = new AdoptionApplication(
                        rs.getString("application_id"),
                        adopter,
                        animal,
                        applicationDate,
                        status
                    );
                    apps.add(app);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading applications: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Error parsing application data: " + e.getMessage());
        }
        return apps;
    }

    // ==================== VOLUNTEERS & TASKS ====================

    /** Inserts or replaces a volunteer by volunteer ID. */
    public static void saveVolunteer(Volunteer v) {
        String sql = """
            INSERT OR REPLACE INTO volunteers (volunteer_id, name, phone, skills, availability)
            VALUES (?, ?, ?, ?, ?);
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getVolunteerId());
            ps.setString(2, v.getName());
            ps.setString(3, v.getPhone());
            ps.setString(4, v.getSkills());
            ps.setString(5, v.getAvailability());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving volunteer: " + e.getMessage());
        }
    }

    /** Deletes a volunteer by ID (foreign keys prevent deletion while tasks still reference them). */
    public static void deleteVolunteer(String volunteerId) {
        String sql = "DELETE FROM volunteers WHERE volunteer_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, volunteerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting volunteer: " + e.getMessage());
        }
    }

    /** Loads all registered volunteers. */
    public static List<Volunteer> loadAllVolunteers() {
        List<Volunteer> list = new ArrayList<>();
        String sql = "SELECT * FROM volunteers;";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String volunteerId = rs.getString("volunteer_id");
                try {
                    list.add(new Volunteer(
                        volunteerId,
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("skills"),
                        rs.getString("availability")
                    ));
                } catch (IllegalArgumentException e) {
                    // Skip legacy rows with invalid phone numbers without aborting the load.
                    System.err.println(
                        "Skipping volunteer '" + volunteerId + "': " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading volunteers: " + e.getMessage());
        }
        return list;
    }

    /** Inserts or replaces a shelter task by task ID. */
    public static void saveTask(ShelterTask task) {
        String sql = """
            INSERT OR REPLACE INTO shelter_tasks (task_id, volunteer_id, description, scheduled_date, completed)
            VALUES (?, ?, ?, ?, ?);
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, task.getTaskId());
            ps.setString(2, task.getVolunteerId());
            ps.setString(3, task.getDescription());
            ps.setString(4, task.getScheduledDate().toString());
            ps.setInt(5, task.isCompleted() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving task: " + e.getMessage());
        }
    }

    /** Loads all shelter tasks, including unassigned and completed ones. */
    public static List<ShelterTask> loadAllTasks() {
        List<ShelterTask> list = new ArrayList<>();
        String sql = "SELECT * FROM shelter_tasks;";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ShelterTask(
                    rs.getString("task_id"),
                    rs.getString("volunteer_id"),
                    rs.getString("description"),
                    LocalDate.parse(rs.getString("scheduled_date")),
                    rs.getInt("completed") == 1
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
        return list;
    }

    // ==================== RESOURCES ====================

    /** Inserts or replaces a resource item by item ID. */
    public static void saveResourceItem(ResourceItem item) {
        String sql = """
            INSERT OR REPLACE INTO resources (item_id, name, category, quantity, min_threshold)
            VALUES (?, ?, ?, ?, ?);
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemId());
            ps.setString(2, item.getName());
            ps.setString(3, item.getCategory());
            ps.setInt(4, item.getQuantity());
            ps.setInt(5, item.getMinThreshold());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving resource item: " + e.getMessage());
        }
    }

    /** Deletes a resource item by item ID. */
    public static void deleteResourceItem(String itemId) {
        String sql = "DELETE FROM resources WHERE item_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting resource item: " + e.getMessage());
        }
    }

    /** Loads all shelter resource items. */
    public static List<ResourceItem> loadAllResources() {
        List<ResourceItem> list = new ArrayList<>();
        String sql = "SELECT * FROM resources;";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ResourceItem(
                    rs.getString("item_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getInt("quantity"),
                    rs.getInt("min_threshold")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error loading resources: " + e.getMessage());
        }
        return list;
    }

    public static void main(String[] args) {
        initializeDatabase();
        System.out.println("DatabaseManager CRUD bridge ready.");
    }
}