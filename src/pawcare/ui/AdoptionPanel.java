
package pawcare.ui;

import pawcare.manager.AdoptionManager;
import pawcare.manager.AnimalRegistry;
import pawcare.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.List;

/** Swing view for adopter registration, preference-based matching, and application approval/rejection. */
public class AdoptionPanel extends JPanel {

    private final AdoptionManager adoptionManager;
    private final AnimalRegistry animalRegistry;

    // Adopter registration fields
    private JTextField adopterIdField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField addressField;
    private JComboBox<String> speciesCombo;
    private JComboBox<String> breedCombo;
    private JComboBox<String> specialAttributeCombo;
    private JCheckBox anyAgeCheckBox;
    private JSpinner maxAgeYearsSpinner;
    private JSpinner maxAgeMonthsSpinner;

    // Tables
    private JTable adopterTable;
    private JTable animalTable;
    private JTable applicationTable;

    private DefaultTableModel adopterModel;
    private DefaultTableModel animalModel;
    private DefaultTableModel applicationModel;

    // Matching and application controls
    private JComboBox<AdopterOption> adopterCombo;
    private JTextField applicationIdField;

    public AdoptionPanel(AdoptionManager adoptionManager,
                         AnimalRegistry animalRegistry) {

        if (adoptionManager == null || animalRegistry == null) {
            throw new IllegalArgumentException(
                "Managers cannot be null."
            );
        }

        this.adoptionManager = adoptionManager;
        this.animalRegistry = animalRegistry;

        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Register Adopter", createAdopterPanel());
        tabs.addTab("Find Matching Animals", createMatchingPanel());
        tabs.addTab("Applications", createApplicationPanel());

        add(tabs, BorderLayout.CENTER);

        refreshData();
    }

    // ==========================================
    // 1. ADOPTER REGISTRATION PANEL
    // ==========================================

    private JPanel createAdopterPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        adopterIdField = new JTextField(adoptionManager.generateNextAdopterId());
        adopterIdField.setEditable(false);
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        phoneField.setToolTipText("Enter exactly 10 digits (e.g., 0911223344)");
        addressField = new JTextField();

        speciesCombo = new JComboBox<>(
            new String[]{"Any", "Dog", "Cat"}
        );
        breedCombo = new JComboBox<>();
        specialAttributeCombo = new JComboBox<>();

        anyAgeCheckBox = new JCheckBox("Any Age", true);
        maxAgeYearsSpinner =
            new JSpinner(new SpinnerNumberModel(0, 0, 30, 1));
        maxAgeMonthsSpinner =
            new JSpinner(new SpinnerNumberModel(0, 0, 11, 1));
        maxAgeYearsSpinner.setEnabled(false);
        maxAgeMonthsSpinner.setEnabled(false);

        JPanel maxAgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        maxAgePanel.add(anyAgeCheckBox);
        maxAgePanel.add(new JLabel("Yrs:"));
        maxAgePanel.add(maxAgeYearsSpinner);
        maxAgePanel.add(new JLabel("Mos:"));
        maxAgePanel.add(maxAgeMonthsSpinner);

        speciesCombo.addActionListener(e -> updateSpeciesDependentFields());
        anyAgeCheckBox.addActionListener(e -> {
            boolean anyAge = anyAgeCheckBox.isSelected();
            maxAgeYearsSpinner.setEnabled(!anyAge);
            maxAgeMonthsSpinner.setEnabled(!anyAge);
        });
        updateSpeciesDependentFields();

        form.add(new JLabel("Adopter ID (auto-assigned):"));
        form.add(adopterIdField);

        form.add(new JLabel("Full Name:"));
        form.add(nameField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Phone (10 digits):"));
        form.add(phoneField);

        form.add(new JLabel("Address:"));
        form.add(addressField);

        form.add(new JLabel("Preferred Species:"));
        form.add(speciesCombo);

        form.add(new JLabel("Preferred Breed:"));
        form.add(breedCombo);

        form.add(new JLabel("Special Attribute:"));
        form.add(specialAttributeCombo);

        form.add(new JLabel("Preferred Max Age:"));
        form.add(maxAgePanel);

        JButton registerButton = new JButton("Register Adopter");
        registerButton.addActionListener(e -> registerAdopter());

        form.add(new JLabel());
        form.add(registerButton);

        adopterModel = new DefaultTableModel(
            new String[]{
                "Adopter ID", "Name", "Email", "Phone", "Address",
                "Species", "Breed", "Special Attribute", "Max Age"
            }, 0
        );

        adopterTable = new JTable(adopterModel);
        adopterTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(adopterTable), BorderLayout.CENTER);

        return panel;
    }

    /** Registers an adopter with the selected species and maximum-age preferences. */
    private void registerAdopter() {

        try {
            String id = adoptionManager.generateNextAdopterId();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            String species = (String) speciesCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty()
                    || address.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please complete all adopter fields."
                );
                return;
            }

            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(
                    this,
                    "Phone number must be exactly 10 digits (e.g., 0911223344).",
                    "Invalid Phone Number",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            int maxAge;
            if (anyAgeCheckBox.isSelected()) {
                maxAge = Integer.MAX_VALUE;
            } else {
                maxAge = (Integer) maxAgeYearsSpinner.getValue() * 12
                    + (Integer) maxAgeMonthsSpinner.getValue();
                if (maxAge < 1) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Maximum age must be at least 1 month.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }
            }

            Adopter adopter = new Adopter(
                id, name, email, phone, address
            );

            adopter.setPreferredSpecies(species);
            adopter.setPreferredBreed((String) breedCombo.getSelectedItem());
            adopter.setPreferredSpecialAttribute(
                (String) specialAttributeCombo.getSelectedItem());
            adopter.setPreferredAgeMax(maxAge);

            boolean registered =
                adoptionManager.registerAdopter(adopter);

            if (registered) {

                JOptionPane.showMessageDialog(
                    this,
                    "Adopter registered successfully! ID: " + id
                );

                nameField.setText("");
                emailField.setText("");
                phoneField.setText("");
                addressField.setText("");
                speciesCombo.setSelectedIndex(0);
                breedCombo.setSelectedItem("Any");
                specialAttributeCombo.setSelectedItem("Any");
                anyAgeCheckBox.setSelected(true);
                maxAgeYearsSpinner.setValue(0);
                maxAgeMonthsSpinner.setValue(0);

                refreshData();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Registration failed."
                );
            }

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
        }
    }

    // ==========================================
    // 2. MATCHING ANIMALS PANEL
    // ==========================================

    private JPanel createMatchingPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));

        adopterCombo = new JComboBox<>();

        JButton findButton = new JButton("Find Matching Animals");
        findButton.addActionListener(e -> findMatchingAnimals());

        applicationIdField =
                new JTextField(adoptionManager.generateNextApplicationId(), 14);
        applicationIdField.setEditable(false);

        JButton submitButton = new JButton("Submit Application");
        submitButton.addActionListener(e -> submitApplication());

        controls.add(new JLabel("Select Adopter:"));
        controls.add(adopterCombo);
        controls.add(findButton);
        controls.add(new JLabel("Application ID (auto-assigned):"));
        controls.add(applicationIdField);
        controls.add(submitButton);

        animalModel = new DefaultTableModel(
            new String[]{
                "Animal ID", "Name", "Species", "Age", "Breed", "Special Attribute"
            }, 0
        );

        animalTable = new JTable(animalModel);
        animalTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        animalTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        setColumnWidths(animalTable, new int[]{110, 130, 80, 85, 120, 120});

        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(animalTable), BorderLayout.CENTER);

        return panel;
    }

    /** Lists available animals matching the selected adopter's preferences. */
    private void findMatchingAnimals() {

        AdopterOption selected =
            (AdopterOption) adopterCombo.getSelectedItem();

        if (selected == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please register or select an adopter first."
            );
            return;
        }

        List<Animal> matches =
            adoptionManager.findMatchingAnimals(
                selected.adopter.getAdopterId()
            );

        animalModel.setRowCount(0);

        if (matches == null || matches.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No matching animals found for this adopter.",
                "No Matches",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        for (Animal animal : matches) {

            animalModel.addRow(new Object[]{
                animal.getFormattedId(),
                animal.getName(),
                getSpecies(animal),
                animal.getFormattedAge(),
                animal.getBreed(),
                getSpecialAttribute(animal)
            });
        }

        JOptionPane.showMessageDialog(
            this,
            matches.size() + " matching animal(s) found."
        );
    }

    // ==========================================
    // 3. SUBMIT APPLICATION
    // ==========================================

    /** Submits an adoption application for the selected adopter and animal. */
    private void submitApplication() {

        AdopterOption selected =
            (AdopterOption) adopterCombo.getSelectedItem();

        int row = animalTable.getSelectedRow();

        if (selected == null || row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an adopter and an animal."
            );
            return;
        }

        String applicationId =
            adoptionManager.generateNextApplicationId();

        int modelRow = animalTable.convertRowIndexToModel(row);
        int animalId = Animal.parseFormattedId(
            animalModel.getValueAt(modelRow, 0).toString());

        if (animalRegistry.findById(animalId) == null) {
            JOptionPane.showMessageDialog(
                this,
                "This animal is no longer registered."
            );
            return;
        }

        AdoptionApplication application =
            adoptionManager.createApplication(
                applicationId,
                selected.adopter.getAdopterId(),
                animalId
            );

        if (application != null) {

            JOptionPane.showMessageDialog(
                this,
                "Adoption application submitted successfully! ID: "
                        + applicationId
            );

            refreshData();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Application could not be submitted. "
                + "Check the IDs and animal availability."
            );
        }
    }

    // ==========================================
    // 4. APPLICATIONS PANEL
    // ==========================================

    private JPanel createApplicationPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        applicationModel = new DefaultTableModel(
            new String[]{
                "Application ID", "Adopter", "Animal", "Date", "Status"
            }, 0
        );

        applicationTable = new JTable(applicationModel);
        applicationTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        setColumnWidths(
            applicationTable,
            new int[]{110, 150, 150, 110, 100}
        );

        JPanel buttons = new JPanel(new FlowLayout());

        JButton approveButton = new JButton("Approve");
        JButton rejectButton = new JButton("Reject");
        JButton refreshButton = new JButton("Refresh");

        approveButton.addActionListener(e -> approveApplication());
        rejectButton.addActionListener(e -> rejectApplication());
        refreshButton.addActionListener(e -> refreshData());

        buttons.add(approveButton);
        buttons.add(rejectButton);
        buttons.add(refreshButton);

        panel.add(new JScrollPane(applicationTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    /** Approves the selected pending application after confirmation, marking its animal adopted. */
    private void approveApplication() {

        String id = getSelectedApplicationId();

        if (id == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to approve this application?\n"
            + "The animal will be marked as adopted.",
            "Confirm Adoption",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean approved = adoptionManager.approveApplication(id);

        if (approved) {
            JOptionPane.showMessageDialog(
                this,
                "Application approved successfully!"
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Application could not be approved."
            );
        }

        refreshData();
    }

    /** Rejects the selected pending application after confirmation. */
    private void rejectApplication() {

        String id = getSelectedApplicationId();

        if (id == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to reject this application?",
            "Confirm Rejection",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean rejected = adoptionManager.rejectApplication(id);

        if (rejected) {
            JOptionPane.showMessageDialog(
                this,
                "Application rejected successfully."
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Application could not be rejected."
            );
        }

        refreshData();
    }

    private String getSelectedApplicationId() {

        int row = applicationTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an application first."
            );
            return null;
        }

        int modelRow =
            applicationTable.convertRowIndexToModel(row);

        return applicationModel.getValueAt(modelRow, 0).toString();
    }

    // ==========================================
    // 5. REFRESH DATA
    // ==========================================

    /** Refreshes the adopter table, adopter combo box, and application table from the managers. */
    public void refreshData() {

        if (adopterModel != null) {

            adopterModel.setRowCount(0);
            adopterCombo.removeAllItems();

            for (Adopter adopter : adoptionManager.getAllAdopters()) {

                adopterModel.addRow(new Object[]{
                    adopter.getAdopterId(),
                    adopter.getName(),
                    adopter.getEmail(),
                    adopter.getPhoneNumber(),
                    adopter.getAddress(),
                    adopter.getPreferredSpecies(),
                    adopter.getPreferredBreed(),
                    adopter.getPreferredSpecialAttribute(),
                    adopter.getPreferredAgeMax() == Integer.MAX_VALUE
                        ? "Any" : Animal.formatAge(adopter.getPreferredAgeMax())
                });

                adopterCombo.addItem(new AdopterOption(adopter));
            }
        }

        if (applicationModel != null) {

            applicationModel.setRowCount(0);

            for (AdoptionApplication application :
                    adoptionManager.getAllApplications()) {

                String status = String.valueOf(
                    application.getStatus()
                ).toUpperCase();

                applicationModel.addRow(new Object[]{
                    application.getApplicationId(),
                    application.getAdopter().getName(),
                    application.getAnimal().getName(),
                    application.getApplicationDate(),
                    status
                });
            }
        }

        adopterIdField.setText(adoptionManager.generateNextAdopterId());
        applicationIdField.setText(adoptionManager.generateNextApplicationId());
        updateSpeciesDependentFields();
    }

    // ==========================================
    // 6. HELPER METHODS
    // ==========================================

    private void setColumnWidths(JTable table, int[] widths) {

        TableColumnModel columns = table.getColumnModel();

        for (int i = 0; i < widths.length
                && i < columns.getColumnCount(); i++) {

            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private String getSpecies(Animal animal) {

        if (animal instanceof Dog) {
            return "Dog";
        }

        if (animal instanceof Cat) {
            return "Cat";
        }

        return "Other";
    }

    /** Returns the species-specific special attribute label for an animal. */
    private static String getSpecialAttribute(Animal animal) {

        if (animal instanceof Dog) {
            return ((Dog) animal).isTrained() ? "Trained" : "Untrained";
        }

        if (animal instanceof Cat) {
            return ((Cat) animal).isIndoor() ? "Indoor" : "Outdoor";
        }

        return "Any";
    }

    /** Rebuilds the dynamic breed and special-attribute choices for the preferred species. */
    private void updateSpeciesDependentFields() {

        Object currentBreed = breedCombo.getSelectedItem();
        Object currentSpecial = specialAttributeCombo.getSelectedItem();
        String species = (String) speciesCombo.getSelectedItem();

        DefaultComboBoxModel<String> breeds = new DefaultComboBoxModel<>();
        breeds.addElement("Any");
        for (String breed : animalRegistry.getRegisteredBreeds(species)) {
            breeds.addElement(breed);
        }
        breedCombo.setModel(breeds);
        if (currentBreed != null) {
            breedCombo.setSelectedItem(currentBreed);
        }
        if (breedCombo.getSelectedItem() == null) {
            breedCombo.setSelectedItem("Any");
        }

        String[] specialOptions;
        boolean enabled;
        if ("Dog".equals(species)) {
            specialOptions = new String[]{"Any", "Trained", "Untrained"};
            enabled = true;
        } else if ("Cat".equals(species)) {
            specialOptions = new String[]{"Any", "Indoor", "Outdoor"};
            enabled = true;
        } else {
            specialOptions = new String[]{"Any"};
            enabled = false;
        }
        specialAttributeCombo.setEnabled(enabled);
        specialAttributeCombo.setModel(new DefaultComboBoxModel<>(specialOptions));
        if (enabled && currentSpecial != null) {
            specialAttributeCombo.setSelectedItem(currentSpecial);
        }
        if (specialAttributeCombo.getSelectedItem() == null || !enabled) {
            specialAttributeCombo.setSelectedItem("Any");
        }
    }

    /** Combo-box wrapper whose label displays an adopter's ID, name, and preferences. */
    private static class AdopterOption {

        private final Adopter adopter;

        public AdopterOption(Adopter adopter) {
            this.adopter = adopter;
        }

        @Override
        public String toString() {
            String maxAge = adopter.getPreferredAgeMax() == Integer.MAX_VALUE
                ? "Any" : Animal.formatAge(adopter.getPreferredAgeMax());
            return adopter.getAdopterId()
                + " - " + adopter.getName()
                + " | " + adopter.getPreferredSpecies()
                + " | " + adopter.getPreferredBreed()
                + " | " + adopter.getPreferredSpecialAttribute()
                + " | Max Age: " + maxAge;
        }
    }
}
