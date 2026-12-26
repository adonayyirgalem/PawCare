
package pawcare.ui;

import pawcare.model.*;
import pawcare.manager.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Swing view for inspecting an animal's medical history and recording new medical visits. */
public class MedicalPanel extends JPanel {

    private AnimalRegistry animalRegistry;

    private JComboBox<Animal> animalDropdown;
    private JTextArea medicalHistory;
    private JLabel animalSummary;

    private JTextField vaccinationField;
    private JTextField diagnosisField;
    private JTextField treatmentField;
    private JTextField dateField;

    public MedicalPanel(AnimalRegistry animalRegistry) {

        this.animalRegistry = animalRegistry;

        setLayout(new BorderLayout(10, 10));

        // TOP PANEL: Select animal
        JPanel topPanel = new JPanel();

        topPanel.add(new JLabel("Select Animal:"));

        animalDropdown = new JComboBox<>();
        topPanel.add(animalDropdown);

        JButton viewButton = new JButton("View History");
        topPanel.add(viewButton);

        add(topPanel, BorderLayout.NORTH);

        // CENTER PANEL: Summary and medical history
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));

        // Animal summary
        animalSummary = new JLabel("Select an animal to view details.");
        animalSummary.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        centerPanel.add(animalSummary, BorderLayout.NORTH);

        // Medical history
        medicalHistory = new JTextArea(12, 40);
        medicalHistory.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(medicalHistory);

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // BOTTOM PANEL: Add medical record
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        vaccinationField = new JTextField();
        diagnosisField = new JTextField();
        treatmentField = new JTextField();

        // Automatically set today's date
        dateField = new JTextField(LocalDate.now().toString());

        formPanel.add(new JLabel("Vaccination:"));
        formPanel.add(vaccinationField);

        formPanel.add(new JLabel("Diagnosis:"));
        formPanel.add(diagnosisField);

        formPanel.add(new JLabel("Treatment:"));
        formPanel.add(treatmentField);

        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(dateField);

        JButton addButton = new JButton("Add Medical Record");
        formPanel.add(addButton);

        add(formPanel, BorderLayout.SOUTH);

        // Load animals
        loadAnimals();

        // Button actions
        viewButton.addActionListener(e -> viewHistory());

        addButton.addActionListener(e -> addMedicalRecord());

        // Update summary when selected animal changes
        animalDropdown.addActionListener(e -> updateAnimalSummary());
    }

    private void loadAnimals() {
        refreshData();
    }

    /** Reloads the animal dropdown and medical history, keeping the current selection when possible. */
    public void refreshData() {
        Animal selectedAnimal = (Animal) animalDropdown.getSelectedItem();
        Integer selectedId = (selectedAnimal == null) ? null : selectedAnimal.getId();

        animalDropdown.removeAllItems();

        Animal toSelect = null;
        for (Animal animal : animalRegistry.getAllAnimals()) {
            animalDropdown.addItem(animal);
            if (selectedId != null && animal.getId() == selectedId) {
                toSelect = animal;
            }
        }

        if (toSelect != null) {
            animalDropdown.setSelectedItem(toSelect);
            medicalHistory.setText(toSelect.viewMedicalHistory());
        } else if (animalDropdown.getItemCount() > 0) {
            Animal first = animalDropdown.getItemAt(0);
            animalDropdown.setSelectedItem(first);
            medicalHistory.setText(first.viewMedicalHistory());
        } else {
            medicalHistory.setText("");
        }
    }

    /** Updates the summary label with the selected animal's species, breed, age, and health status. */
    private void updateAnimalSummary() {

        Animal selectedAnimal =
                (Animal) animalDropdown.getSelectedItem();

        if (selectedAnimal == null) {
            animalSummary.setText("No animal selected.");
            return;
        }

        String species = selectedAnimal instanceof Dog ? "Dog"
                : (selectedAnimal instanceof Cat ? "Cat"
                : selectedAnimal.getClass().getSimpleName());

        animalSummary.setText(
                "Species: " + species
                + " | Breed: " + selectedAnimal.getBreed()
                + " | Age: " + selectedAnimal.getFormattedAge()
                + " | Health Status: " + selectedAnimal.getHealthStatus()
        );
    }

    /** Displays the selected animal's medical history. */
    private void viewHistory() {

        Animal selectedAnimal =
                (Animal) animalDropdown.getSelectedItem();

        if (selectedAnimal == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an animal.");
            return;
        }

        updateAnimalSummary();

        medicalHistory.setText(
                selectedAnimal.viewMedicalHistory()
        );
    }

    /** Validates and saves a new medical record for the selected animal, then clears the form. */
    private void addMedicalRecord() {

        Animal selectedAnimal =
                (Animal) animalDropdown.getSelectedItem();

        if (selectedAnimal == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an animal.");
            return;
        }

        try {

            String vaccination =
                    vaccinationField.getText().trim();

            String diagnosis =
                    diagnosisField.getText().trim();

            String treatment =
                    treatmentField.getText().trim();

            String dateText = dateField.getText().trim();
            LocalDate date;
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid date format. Please use YYYY-MM-DD.",
                        "Invalid Date",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (vaccination.isEmpty()
                    || diagnosis.isEmpty()
                    || treatment.isEmpty()) {

                throw new IllegalArgumentException(
                        "All fields must be completed."
                );
            }

            MedicalRecord record = new MedicalRecord(
                    vaccination,
                    diagnosis,
                    treatment,
                    date
            );

            boolean saved = animalRegistry.addMedicalRecord(selectedAnimal.getId(), record);

            if (!saved) {
                JOptionPane.showMessageDialog(this,
                        "Unable to save medical record. Please refresh and try again.",
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Success message
            JOptionPane.showMessageDialog(this,
                    "Medical record added successfully!");

            // Refresh medical history
            medicalHistory.setText(
                    selectedAnimal.viewMedicalHistory()
            );

            // Refresh animal summary
            updateAnimalSummary();

            // Clear input fields
            vaccinationField.setText("");
            diagnosisField.setText("");
            treatmentField.setText("");

            // Reset date to today's date
            dateField.setText(LocalDate.now().toString());

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
