# PawCare: Animal Rescue, Shelter Management, and Adoption System

**CS 2010: Object Oriented Programming — Group 5 (Department of Biotechnology, Shaggar Institute of Technology)**

## About the Project

Animal rescue organizations must coordinate rescue intake, medical care, volunteer work, adoption requests, shelter capacity, and supplies. Manual logs and disconnected spreadsheets make those workflows slow and error-prone.

**PawCare** is a finished Java desktop application that centralizes shelter operations from rescue through adoption. It combines an object-oriented domain model, `HashMap`/`ArrayList` collections, SQLite persistence, a Java Swing desktop interface, and the Nimbus Look & Feel.

---

## Final Release Features

### Desktop Application (`pawcare.Main`)

PawCare opens a six-tab Swing window:

| Tab | What it does |
| :--- | :--- |
| **Dashboard** | Shows rescued, available, adopted, and pending totals; shelter occupancy progress; low-stock alerts; and a **View Full Report** dialog. |
| **Animals** | Registers animals with auto-assigned `ANM-` IDs, Years + Months age entry, formatted ages, name/age search, standardized health status dropdowns, and deletion; keeps shelter occupancy in sync. |
| **Medical** | Selects an animal, shows its summary (including formatted age) and history, records vaccination/diagnosis/treatment with a validated `YYYY-MM-DD` date, and clears the form after saving. |
| **Adoptions** | Registers adopters with auto-assigned `ADP-` IDs, 10-digit phone validation, and dynamic species/breed/special-attribute/month-level max-age preferences; matches animals, submits `APP-` applications, and approves/rejects them with confirmation dialogs. |
| **Volunteers** | Registers and deletes volunteers, adds shelter tasks with scheduled dates, filters pending tasks, marks tasks complete, and reassigns tasks. |
| **Resources** | Add/update/remove shelter resources with validation, low-stock row highlighting, delete confirmation, and live occupancy/stock indicators. |

The dashboard and resource views show **low-stock alerts** using each item's minimum threshold. Adoption matching compares all adopter preferences — species, breed, species-specific special attribute (`Trained`/`Untrained` for dogs, `Indoor`/`Outdoor` for cats), and maximum age in months — and approval automatically marks the animal as unavailable. `ReportGenerator.generateFullReport()` produces a complete shelter report with animal, adoption, occupancy, and low-stock sections.

### Workflow Upgrades

- **Automatic sequential prefixed IDs:** `ANM-000001`, `ADP-000001`, `APP-000001`, `VOL-000001`, `TSK-000001`, and `RES-000001` are generated from `max(existing numeric ID) + 1` so staff never type IDs manually.
- **Standardized health status dropdowns:** register and edit health status using `Healthy`, `Needs Attention`, `Injured`, `Under Treatment`, `Quarantined`, and `Recovered`.
- **10-digit phone validation:** adopters and volunteers must provide exactly 10 digits (e.g., `0911223344`).
- **Month-level animal ages:** ages are stored in total months, entered via Years + Months spinners, displayed as `1 yr 6 mos`, and searchable by name and/or age range.
- **Dynamic adopter matching:** breed options are populated from registered animals and special-attribute options adapt to the selected species, all persisted in SQLite.

### SQLite Persistence (`data/pawcare.db`)

`DatabaseManager` creates and manages all **7 tables**:

1. `animals`
2. `medical_records`
3. `adopters`
4. `adoption_applications`
5. `volunteers`
6. `shelter_tasks`
7. `resources`

All UI mutations pass through the managers before reaching `DatabaseManager`, so changes survive application restarts. The database file is generated automatically and is ignored by Git.

### Console Verification

- `pawcare.PawCareDemo` demonstrates polymorphic animal behavior, registry searches, medical records, and the adoption workflow.
- `pawcare.InventoryTest` verifies shelter capacity and resource/low-stock behavior.

---

## OOP Concepts

- **Encapsulation:** Private fields with validated constructors, getters, and setters protect domain state.
- **Inheritance:** Abstract `Animal` is extended by `Dog` and `Cat`, each providing species-specific behavior.
- **Polymorphism:** Overridden methods such as feeding and species behavior are invoked through the `Animal` base type.
- **Abstraction:** `Animal` and the `Adoptable` interface define shared contracts while hiding implementation details.
- **Association and Composition:** Animals own medical histories; adopters submit applications; applications reference animals; volunteers own shelter tasks.
- **Collections:** `HashMap<Integer, Animal>` and `HashMap<String, ...>` provide fast ID lookups; `ArrayList<...>` preserves ordered lists for animals, records, applications, tasks, and resources.
- **Layered design:** `model` holds domain state, `manager` coordinates business rules, `db` handles SQLite CRUD, and `ui` renders the Swing interface.

---

## Project Structure

```text
PawCare/
├── .vscode/
│   └── settings.json                 # VS Code source path, output path, and lib/*.jar classpath
├── lib/
│   └── sqlite-jdbc-3.54.1.0.jar      # SQLite JDBC driver
├── data/
│   └── pawcare.db                    # Generated local database (ignored by Git)
├── ReadMe.md
└── src/
    └── pawcare/
        ├── Main.java                 # Nimbus setup, manager loading, GUI launch
        ├── PawCareDemo.java           # Console domain demo
        ├── InventoryTest.java         # Console inventory verification
        ├── db/
        │   └── DatabaseManager.java   # Schema creation and SQLite CRUD
        ├── manager/
        │   ├── AnimalRegistry.java
        │   ├── AdoptionManager.java
        │   ├── VolunteerManager.java
        │   ├── InventoryManager.java
        │   └── ReportGenerator.java
        ├── model/
        │   ├── Animal.java
        │   ├── Dog.java
        │   ├── Cat.java
        │   ├── Adoptable.java
        │   ├── MedicalRecord.java
        │   ├── Adopter.java
        │   ├── AdoptionApplication.java
        │   ├── Volunteer.java
        │   ├── ShelterTask.java
        │   └── ResourceItem.java
        └── ui/
            ├── PawCareGUI.java
            ├── DashboardPanel.java
            ├── AnimalPanel.java
            ├── MedicalPanel.java
            ├── AdoptionPanel.java
            ├── AdoptionPanelTest.java
            ├── VolunteerPanel.java
            └── ResourcePanel.java
```

---

## Setup and Running in VS Code

1. Install a JDK (Java 11 or newer; verified with JDK 25) and the **Extension Pack for Java**.
2. Open the `PawCare` folder in VS Code.
3. Keep the provided `.vscode/settings.json`:
   - `"java.project.sourcePaths": ["src"]`
   - `"java.project.outputPath": "bin"`
   - `"java.project.referencedLibraries": ["lib/**/*.jar"]`
4. Open `src/pawcare/Main.java` and use the **Run** button above `main`, or run this from the VS Code terminal.

**Windows PowerShell:**

```powershell
$sources = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\sqlite-jdbc-3.54.1.0.jar" -d bin $sources

java -cp "bin;lib\sqlite-jdbc-3.54.1.0.jar" pawcare.Main
java -cp "bin;lib\sqlite-jdbc-3.54.1.0.jar" pawcare.PawCareDemo
java -cp "bin;lib\sqlite-jdbc-3.54.1.0.jar" pawcare.InventoryTest
```

**macOS / Linux:**

```bash
javac -cp "lib/sqlite-jdbc-3.54.1.0.jar" -d bin $(find src -name '*.java')

java -cp "bin:lib/sqlite-jdbc-3.54.1.0.jar" pawcare.Main
java -cp "bin:lib/sqlite-jdbc-3.54.1.0.jar" pawcare.PawCareDemo
java -cp "bin:lib/sqlite-jdbc-3.54.1.0.jar" pawcare.InventoryTest
```

`data/pawcare.db` is created on first launch. To keep the repository clean, run from a temporary working directory when testing. On newer JDKs, add `--enable-native-access=ALL-UNNAMED` before `-cp` if the SQLite driver reports a native-access warning.

---

## Tools and Technologies

| Technology | Purpose |
| :--- | :--- |
| **Java SE** | Core programming language and `java.time` date validation |
| **Java Swing** | Desktop GUI, tabbed panels, tables, dialogs, and progress bar |
| **Nimbus Look & Feel** | Consistent cross-platform desktop theme |
| **SQLite** | Lightweight relational persistence in `data/pawcare.db` |
| **sqlite-jdbc 3.54.1.0** | Java-to-SQLite driver |
| **HashMap and ArrayList** | In-memory indexing and ordered record collections |
| **VS Code + Java Extension Pack** | Editing, classpath management, and running the app |
| **Git and GitHub** | Version control and team collaboration |

---

## Third-Party Libraries & Acknowledgments

- **Xerial SQLite JDBC Driver (`sqlite-jdbc-3.54.1.0.jar`)** — provides Java-to-SQLite connectivity for `DatabaseManager` and all database-backed CRUD operations. It is open-source software released under the **Apache License 2.0** (https://github.com/xerial/sqlite-jdbc).
- **Java Swing and Nimbus Look & Feel** (Java SE standard library) — provide the desktop window, tabbed panels, tables, dialogs, progress bar, and cross-platform Nimbus theme; no external UI library is required.

---

## Group 5 Members

| Member | Main contribution |
| :--- | :--- |
| **Adonay Yirgalem** | Project integration, SQLite persistence wiring, core domain classes, demos, and verification |
| **Firaol** | Dashboard design and main GUI integration |
| **Rediet** | Animal management and resource/inventory panels |
| **Yanet** | Medical records and volunteer/task panels |
| **Kiya** | Adoption workflow, preference matching, and shelter reporting |
