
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
    private JTextField maxAgeField;
    private JComboBox<String> speciesCombo;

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

        adopterIdField = new JTextField();
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        phoneField.setToolTipText("Enter exactly 10 digits (e.g., 0911223344)");
        addressField = new JTextField();
        maxAgeField = new JTextField("Any");

        speciesCombo = new JComboBox<>(
            new String[]{"Any", "Dog", "Cat"}
        );

        form.add(new JLabel("Adopter ID:"));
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

        form.add(new JLabel("Maximum Animal Age:"));
        form.add(maxAgeField);

        JButton registerButton = new JButton("Register Adopter");
        registerButton.addActionListener(e -> registerAdopter());

        form.add(new JLabel());
        form.add(registerButton);

        adopterModel = new DefaultTableModel(
            new String[]{
                "Adopter ID", "Name", "Email",
                "Phone", "Address", "Species", "Max Age"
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
            String id = adopterIdField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            String species = (String) speciesCombo.getSelectedItem();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty()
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

            String ageText = maxAgeField.getText().trim();
            int maxAge;

            if (ageText.equalsIgnoreCase("Any")) {
                maxAge = Integer.MAX_VALUE;
            } else {
                maxAge = Integer.parseInt(ageText);

                if (maxAge < 0) {
                    throw new IllegalArgumentException(
                        "Maximum age cannot be negative."
                    );
                }
            }

            Adopter adopter = new Adopter(
                id, name, email, phone, address
            );

            adopter.setPreferredSpecies(species);
            adopter.setPreferredAgeMax(maxAge);

            boolean registered =
                adoptionManager.registerAdopter(adopter);

            if (registered) {

                JOptionPane.showMessageDialog(
                    this,
                    "Adopter registered successfully!"
                );

                adopterIdField.setText("");
                nameField.setText("");
                emailField.setText("");
                phoneField.setText("");
                addressField.setText("");
                maxAgeField.setText("Any");
                speciesCombo.setSelectedIndex(0);

                refreshData();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Registration failed. Check the adopter ID."
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid maximum age or 'Any'."
            );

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

        applicationIdField = new JTextField(10);

        JButton submitButton = new JButton("Submit Application");
        submitButton.addActionListener(e -> submitApplication());

        controls.add(new JLabel("Select Adopter:"));
        controls.add(adopterCombo);
        controls.add(findButton);
        controls.add(new JLabel("Application ID:"));
        controls.add(applicationIdField);
        controls.add(submitButton);

        animalModel = new DefaultTableModel(
            new String[]{
                "Animal ID", "Name", "Species", "Age", "Breed"
            }, 0
        );

        animalTable = new JTable(animalModel);
        animalTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        animalTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        setColumnWidths(animalTable, new int[]{80, 130, 100, 60, 130});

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
                animal.getId(),
                animal.getName(),
                getSpecies(animal),
                animal.getAge(),
                animal.getBreed()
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
            applicationIdField.getText().trim();

        if (applicationId.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter an application ID."
            );
            return;
        }

        int modelRow = animalTable.convertRowIndexToModel(row);
        int animalId = (Integer) animalModel.getValueAt(modelRow, 0);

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
                "Adoption application submitted successfully!"
            );

            applicationIdField.setText("");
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
                    adopter.getPreferredAgeMax() == Integer.MAX_VALUE
                        ? "Any" : adopter.getPreferredAgeMax()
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

    /** Combo-box wrapper whose label displays an adopter's ID and name. */
    private static class AdopterOption {

        private final Adopter adopter;

        public AdopterOption(Adopter adopter) {
            this.adopter = adopter;
        }

        @Override
        public String toString() {
            return adopter.getAdopterId()
                + " - " + adopter.getName();
        }
    }
}
