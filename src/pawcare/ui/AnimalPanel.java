package pawcare.ui;

import pawcare.manager.AnimalRegistry;
import pawcare.manager.InventoryManager;
import pawcare.model.Animal;
import pawcare.model.Dog;
import pawcare.model.Cat;
import pawcare.model.Adoptable;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Swing view for registering, searching, editing health status, and deleting rescued animals. */
public class AnimalPanel extends JPanel {

    private AnimalRegistry animalRegistry;
    private InventoryManager inventoryManager;
    private JTable animalTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> ageFilter;
    private JSpinner maxYearsSpinner;
    private JSpinner maxMonthsSpinner;

    /** Age filter choices for the animal search bar. */
    private static final String[] AGE_FILTER_OPTIONS = {
            "All Ages", "Under 6 mos", "6–12 mos",
            "1–3 yrs", "3+ yrs", "Custom Max Age"
    };

    public AnimalPanel(AnimalRegistry animalRegistry) {
        this(animalRegistry, null);
    }

    public AnimalPanel(AnimalRegistry animalRegistry, InventoryManager inventoryManager) {

        if (animalRegistry == null) {
            throw new IllegalArgumentException(
                    "AnimalRegistry cannot be null.");
        }

        this.animalRegistry = animalRegistry;
        this.inventoryManager = inventoryManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Animal Management");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(15);
        ageFilter = new JComboBox<>(AGE_FILTER_OPTIONS);
        maxYearsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 30, 1));
        maxMonthsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 11, 1));
        maxYearsSpinner.setPreferredSize(new java.awt.Dimension(55, 25));
        maxMonthsSpinner.setPreferredSize(new java.awt.Dimension(55, 25));
        maxYearsSpinner.setEnabled(false);
        maxMonthsSpinner.setEnabled(false);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Animal Name:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Age Filter:"));
        searchPanel.add(ageFilter);
        searchPanel.add(new JLabel("Max Yrs:"));
        searchPanel.add(maxYearsSpinner);
        searchPanel.add(new JLabel("Max Mos:"));
        searchPanel.add(maxMonthsSpinner);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "Animal ID", "Species", "Name", "Age", "Breed",
                "Gender", "Health Status", "Rescue Location",
                "Special Attribute", "Adoption Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        animalTable = new JTable(tableModel);
        animalTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        animalTable.setRowHeight(25);

        animalTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] columnWidths = {
                110, 80, 120, 95, 120,
                80, 130, 160, 130, 130
        };

        for (int i = 0; i < columnWidths.length; i++) {
            animalTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(columnWidths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(animalTable);

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Register Animal");
        JButton editHealthButton = new JButton("Edit Health / Status");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(editHealthButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> searchAnimals());

        searchField.addActionListener(e -> searchAnimals());

        ageFilter.addActionListener(e -> {
            boolean custom = "Custom Max Age".equals(ageFilter.getSelectedItem());
            maxYearsSpinner.setEnabled(custom);
            maxMonthsSpinner.setEnabled(custom);
            searchAnimals();
        });

        maxYearsSpinner.addChangeListener(e -> {
            if ("Custom Max Age".equals(ageFilter.getSelectedItem())) {
                searchAnimals();
            }
        });

        maxMonthsSpinner.addChangeListener(e -> {
            if ("Custom Max Age".equals(ageFilter.getSelectedItem())) {
                searchAnimals();
            }
        });

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            ageFilter.setSelectedItem("All Ages");
            refreshTable();
        });

        addButton.addActionListener(e -> registerAnimal());

        editHealthButton.addActionListener(e -> editAnimalHealth());

        deleteButton.addActionListener(e -> deleteAnimal());

        refreshButton.addActionListener(e -> refreshTable());

        refreshTable();
    }

    /** Repopulates the table with all registered animals. */
    private void refreshTable() {

        tableModel.setRowCount(0);

        List<Animal> animals = animalRegistry.getAllAnimals();

        for (Animal animal : animals) {
            addAnimalToTable(animal);
        }
    }

    /** Refreshes the table when PawCareGUI switches tabs. */
    public void refreshData() {
        refreshTable();
    }

    /** Filters the table by name substring and the selected age range. */
    private void searchAnimals() {

        String name = searchField.getText().trim();
        Integer minAge = null;
        Integer maxAge = null;

        switch (String.valueOf(ageFilter.getSelectedItem())) {
            case "Under 6 mos":
                maxAge = 5;
                break;
            case "6–12 mos":
                minAge = 6;
                maxAge = 12;
                break;
            case "1–3 yrs":
                minAge = 12;
                maxAge = 36;
                break;
            case "3+ yrs":
                minAge = 36;
                break;
            case "Custom Max Age":
                maxAge = (Integer) maxYearsSpinner.getValue() * 12
                        + (Integer) maxMonthsSpinner.getValue();
                break;
            default:
                break;
        }

        List<Animal> animals = animalRegistry.searchAnimals(
                name.isEmpty() ? null : name, minAge, maxAge);

        tableModel.setRowCount(0);

        for (Animal animal : animals) {
            addAnimalToTable(animal);
        }

        if (animals.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No animal found matching the search criteria.",
                    "Search Result",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Appends one row, showing species-specific attributes and adoption status. */
    private void addAnimalToTable(Animal animal) {

        String type = "";
        String specialAttribute = "";

        if (animal instanceof Dog) {
            Dog dog = (Dog) animal;
            type = "Dog";
            specialAttribute = dog.isTrained() ? "Trained" : "Not Trained";
        } else if (animal instanceof Cat) {
            Cat cat = (Cat) animal;
            type = "Cat";
            specialAttribute = cat.isIndoor() ? "Indoor" : "Outdoor";
        }

        String adoptionStatus = "Not Available";

        if (animal instanceof Adoptable) {
            Adoptable adoptable = (Adoptable) animal;

            adoptionStatus = adoptable.isAvailableForAdoption()
                    ? "Available"
                    : "Not Available";
        }

        Object[] row = {
                animal.getFormattedId(),
                type,
                animal.getName(),
                animal.getFormattedAge(),
                animal.getBreed(),
                animal.getGender(),
                animal.getHealthStatus(),
                animal.getRescueLocation(),
                specialAttribute,
                adoptionStatus
        };

        tableModel.addRow(row);
    }

    /** Prompts for a new animal's details and registers it while respecting shelter capacity. */
    private void registerAnimal() {

        JTextField idField =
                new JTextField(Animal.formatId(animalRegistry.generateNextAnimalId()));
        idField.setEditable(false);
        JTextField nameField = new JTextField();
        JSpinner yearsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 30, 1));
        JSpinner monthsSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 11, 1));
        JTextField breedField = new JTextField();
        JComboBox<String> healthBox = new JComboBox<>(Animal.HEALTH_STATUS_OPTIONS);
        healthBox.setSelectedItem("Healthy");
        JTextField locationField = new JTextField();

        JComboBox<String> typeBox = new JComboBox<>(new String[] { "Dog", "Cat" });

        JComboBox<String> genderBox = new JComboBox<>(new String[] { "Male", "Female" });

        JCheckBox specialBox = new JCheckBox("Trained");
        JCheckBox availableBox = new JCheckBox("Available for adoption", true);

        JLabel specialLabel = new JLabel("Trained:");

        typeBox.addActionListener(e -> {
            specialLabel.setText(
                    typeBox.getSelectedItem().equals("Dog")
                            ? "Trained:"
                            : "Indoor:");
            specialBox.setText(
                    typeBox.getSelectedItem().equals("Dog")
                            ? "Trained"
                            : "Indoor");
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Animal Type:"));
        form.add(typeBox);

        form.add(new JLabel("Animal ID (auto-assigned):"));
        form.add(idField);

        form.add(new JLabel("Name:"));
        form.add(nameField);

        form.add(new JLabel("Age (Years):"));
        form.add(yearsSpinner);

        form.add(new JLabel("Age (Months):"));
        form.add(monthsSpinner);

        form.add(new JLabel("Breed:"));
        form.add(breedField);

        form.add(new JLabel("Gender:"));
        form.add(genderBox);

        form.add(new JLabel("Health Status:"));
        form.add(healthBox);

        form.add(new JLabel("Rescue Location:"));
        form.add(locationField);

        form.add(specialLabel);
        form.add(specialBox);

        form.add(new JLabel("Adoption:"));
        form.add(availableBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Register New Animal",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        int id = animalRegistry.generateNextAnimalId();
        String name = nameField.getText().trim();
        int age = (Integer) yearsSpinner.getValue() * 12
                + (Integer) monthsSpinner.getValue();
        String breed = breedField.getText().trim();
        String health = (String) healthBox.getSelectedItem();
        String gender = (String) genderBox.getSelectedItem();
        String location = locationField.getText().trim();

        if (age <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter an age of at least 1 month.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (name.isEmpty() || breed.isEmpty()
                || health == null || health.isEmpty() || location.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid information in every field.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Animal animal;

        if (typeBox.getSelectedItem().equals("Dog")) {

            animal = new Dog(
                    id, name, age, breed, health, gender, location,
                    specialBox.isSelected(),
                    availableBox.isSelected());

        } else {

            animal = new Cat(
                    id, name, age, breed, health, gender, location,
                    specialBox.isSelected(),
                    availableBox.isSelected());
        }

        if (inventoryManager != null && availableBox.isSelected()
                && inventoryManager.isShelterFull()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Shelter is at full capacity. Cannot register a new available animal.",
                    "Shelter Full",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean registered = animalRegistry.registerAnimal(animal);

        if (registered) {
            idField.setText(Animal.formatId(animalRegistry.generateNextAnimalId()));
            nameField.setText("");
            yearsSpinner.setValue(0);
            monthsSpinner.setValue(1);
            breedField.setText("");
            healthBox.setSelectedItem("Healthy");
            locationField.setText("");
            specialBox.setSelected(false);
            availableBox.setSelected(true);

            if (inventoryManager != null) {
                inventoryManager.setCurrentOccupancy(
                        animalRegistry.countByAvailability(true));
            }
            refreshTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Animal registered successfully! ID: "
                            + animal.getFormattedId());
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to register animal.",
                    "Registration Failed",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Prompts for and persists a new health status for the selected animal. */
    private void editAnimalHealth() {
        int selectedRow = animalTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an animal first.");
            return;
        }

        int modelRow = animalTable.convertRowIndexToModel(selectedRow);
        int id = Animal.parseFormattedId(
                tableModel.getValueAt(modelRow, 0).toString());
        Animal animal = animalRegistry.findById(id);

        if (animal == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Animal not found.");
            return;
        }

        String[] options = Animal.HEALTH_STATUS_OPTIONS;
        String initialStatus = null;
        for (String option : options) {
            if (option.equals(animal.getHealthStatus())) {
                initialStatus = option;
                break;
            }
        }

        String newHealth = (String) JOptionPane.showInputDialog(
                this,
                "Select the new health status:",
                "Edit Health Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                initialStatus);

        if (newHealth == null) {
            return;
        }

        newHealth = newHealth.trim();

        if (newHealth.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Health status cannot be empty.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean updated = animalRegistry.updateHealthStatus(id, newHealth);

        if (!updated) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update health status.",
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshTable();

        JOptionPane.showMessageDialog(
                this,
                "Animal health status updated successfully!");
    }

    /** Deletes the selected animal after confirmation and updates shelter occupancy. */
    private void deleteAnimal() {

        int selectedRow = animalTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an animal to delete.");
            return;
        }

        int modelRow = animalTable.convertRowIndexToModel(selectedRow);
        int id = Animal.parseFormattedId(
                tableModel.getValueAt(modelRow, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this animal?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            boolean deleted = animalRegistry.removeById(id);

            if (deleted) {
                if (inventoryManager != null) {
                    inventoryManager.setCurrentOccupancy(
                            animalRegistry.countByAvailability(true));
                }
                refreshTable();

                JOptionPane.showMessageDialog(
                        this,
                        "Animal deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to delete animal.");
            }
        }
    }
}
