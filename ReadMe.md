# PawCare: Animal Rescue, Shelter Management, and Adoption System

**CS 2010: Object Oriented Programming — Group 5 (Department of Biotechnology, Shaggar Institute of Technology)**

## About the Project
Animal rescue organizations play a vital role in protecting abandoned, stray, and neglected animals. However, managing rescued animals, maintaining medical records, coordinating volunteers, and processing adoption applications becomes error-prone when handled through manual logs or disconnected spreadsheets.

**PawCare** is a Java desktop application designed to centralize shelter operations from initial rescue through medical care and final adoption. The project applies core object-oriented programming (OOP) principles alongside Java collections (`HashMap` and `ArrayList`), SQLite persistence, and a Java Swing graphical interface.

---

## Current Project Status

### Implemented
- **Core OOP Domain Hierarchy (`pawcare.model`):**
  - Abstract `Animal` base class encapsulating shared attributes and medical history (`ArrayList<MedicalRecord>`), extended by `Dog` and `Cat` with overridden species behaviors.
  - `Adoptable` interface defining adoption availability checks, updates, and status display.
  - `MedicalRecord` with constructor validation and chronological history retrieval (`getLatestMedicalRecord()`).
  - `Adopter` and `AdoptionApplication` (`PENDING`, `APPROVED`, `REJECTED`) with double-adoption prevention tied to `Adoptable`.
- **Registry & Collections (`pawcare.manager`):**
  - `AnimalRegistry` combining `HashMap<Integer, Animal>` for $O(1)$ ID lookup with `ArrayList<Animal>` for ordered listings, case-insensitive name search, and availability counts.
- **Database Foundation (`pawcare.db`):**
  - `DatabaseManager` configured with `sqlite-jdbc` (`data/pawcare.db`), foreign key enforcement, and automatic table creation (`animals`, `medical_records`, `adopters`, `adoption_applications`, `volunteers`, `shelter_tasks`, `resources`).
- **Console Verification:**
  - `Main` and `PawCareDemo` demonstrating polymorphic animal behavior, registry queries, medical record tracking, and adoption approval workflows.

### In Progress (Next Sprint)
- **Persistence Integration:** Connecting managers to `DatabaseManager` CRUD operations so records persist across sessions.
- **Remaining Domain Modules:** `Volunteer` / `ShelterTask` (`VolunteerManager`), shelter capacity & low-stock alerts (`InventoryManager`), adopter preference matching (`AdoptionManager`), and summary metrics (`ReportGenerator`).
- **Desktop GUI (`pawcare.ui`):** Java Swing tabbed interface (`PawCareGUI`) replacing console-only interaction.

---

## Project Structure

```text
PawCare/
├── .vscode/
│   └── settings.json          # Configures src/ source path and lib/*.jar classpath
├── lib/
│   └── sqlite-jdbc-3.54.1.0.jar
├── data/                      # Local SQLite database (pawcare.db, ignored by Git)
└── src/
    └── pawcare/
        ├── Main.java
        ├── PawCareDemo.java
        ├── model/             # Animal, Dog, Cat, Adoptable, MedicalRecord, Adopter, AdoptionApplication, ...
        ├── manager/           # AnimalRegistry, AdoptionManager, VolunteerManager, InventoryManager, ReportGenerator
        ├── db/                # DatabaseManager (SQLite connection & schema initialization)
        └── ui/                # Java Swing panels and main window (in progress)