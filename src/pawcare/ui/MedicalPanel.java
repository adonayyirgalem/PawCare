
package pawcare.ui;

import pawcare.model.*;
import pawcare.manager.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class MedicalPanel extends JPanel {

    private AnimalRegistry animalRegistry;

    private JComboBox<Animal> animalDropdown;
    private JTextArea medicalHistory;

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

        // CENTER PANEL: Medical history
        medicalHistory = new JTextArea(12, 40);

        medicalHistory.setEditable(false);

        JScrollPane scrollPane =
                new JScrollPane(medicalHistory);

        add(scrollPane, BorderLayout.CENTER);

        // BOTTOM PANEL: Add medical record
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        vaccinationField = new JTextField();
        diagnosisField = new JTextField();
        treatmentField = new JTextField();
        dateField = new JTextField();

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
    }

    private void loadAnimals() {

        animalDropdown.removeAllItems();

        // Replace getAllAnimals() if your method has another name
        for (Animal animal : animalRegistry.getAllAnimals()) {
            animalDropdown.addItem(animal);
        }
    }

    private void viewHistory() {

        Animal selectedAnimal =
                (Animal) animalDropdown.getSelectedItem();

        if (selectedAnimal == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an animal.");
            return;
        }

        medicalHistory.setText(
                selectedAnimal.viewMedicalHistory()
        );
    }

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

            LocalDate date =
                    LocalDate.parse(dateField.getText().trim());

            if (vaccination.isEmpty() ||
                diagnosis.isEmpty() ||
                treatment.isEmpty()) {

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

            selectedAnimal.addMedicalRecord(record);

            JOptionPane.showMessageDialog(this,
                    "Medical record added successfully!");

            medicalHistory.setText(
                    selectedAnimal.viewMedicalHistory()
            );

            vaccinationField.setText("");
            diagnosisField.setText("");
            treatmentField.setText("");
            dateField.setText("");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }
}
