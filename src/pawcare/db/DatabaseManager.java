package pawcare.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_FOLDER = "data";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FOLDER + "/pawcare.db";

    public static Connection getConnection() throws SQLException {
        File folder = new File(DB_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() {
        String[] tableStatements = {
            """
            CREATE TABLE IF NOT EXISTS animals (
                id INTEGER PRIMARY KEY,
                species TEXT NOT NULL,
                name TEXT NOT NULL,
                age INTEGER NOT NULL,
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
                preferred_age_max INTEGER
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
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    // Quick standalone test — click "Run" in VS Code to verify SQLite works
    public static void main(String[] args) {
        initializeDatabase();
    }
}