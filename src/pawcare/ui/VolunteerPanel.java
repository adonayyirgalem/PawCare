
package pawcare.ui;

import pawcare.model.*;
import pawcare.manager.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class VolunteerPanel extends JPanel {

    private VolunteerManager volunteerManager;

    private JTable volunteerTable;
    private JTable taskTable;

    private DefaultTableModel volunteerTableModel;
    private DefaultTableModel taskTableModel;

    public VolunteerPanel(VolunteerManager volunteerManager) {

        this.volunteerManager = volunteerManager;

        setLayout(new BorderLayout(10, 10));

        // Create tabs
        JTabbedPane tabs = new JTabbedPane();

        // Volunteer tab
        JPanel volunteerPanel = new JPanel(new BorderLayout());

        volunteerTableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Phone", "Skills", "Availability"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        volunteerTable = new JTable(volunteerTableModel);

        volunteerPanel.add(
                new JScrollPane(volunteerTable),
                BorderLayout.CENTER
        );

        JButton registerButton =
                new JButton("Register Volunteer");

        volunteerPanel.add(registerButton, BorderLayout.SOUTH);

        // Task tab
        JPanel taskPanel = new JPanel(new BorderLayout());

        taskTableModel = new DefaultTableModel(
                new String[]{"Task ID", "Description", "Volunteer ID", "Scheduled Date", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(taskTableModel);

        taskPanel.add(
                new JScrollPane(taskTable),
                BorderLayout.CENTER
        );

        JPanel taskButtons = new JPanel();

        JButton addTaskButton = new JButton("Add Task");

        JButton completeButton =
                new JButton("Mark Completed");

        taskButtons.add(addTaskButton);
        taskButtons.add(completeButton);

        taskPanel.add(taskButtons, BorderLayout.SOUTH);

        tabs.addTab("Volunteers", volunteerPanel);
        tabs.addTab("Shelter Tasks", taskPanel);

        add(tabs, BorderLayout.CENTER);

        // Button actions
        registerButton.addActionListener(
                e -> registerVolunteer()
        );

        addTaskButton.addActionListener(
                e -> addTask()
        );

        completeButton.addActionListener(
                e -> completeTask()
        );

        refreshTables();
    }

    private void registerVolunteer() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField skills = new JTextField();
        JTextField availability = new JTextField();

        Object[] fields = {
                "Volunteer ID:", id,
                "Name:", name,
                "Phone:", phone,
                "Skills:", skills,
                "Availability:", availability
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Register Volunteer",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            try {

                Volunteer volunteer = new Volunteer(
                        id.getText().trim(),
                        name.getText().trim(),
                        phone.getText().trim(),
                        skills.getText().trim(),
                        availability.getText().trim()
                );

                // Replace with your actual manager method
                volunteerManager.registerVolunteer(volunteer);

                refreshTables();

                JOptionPane.showMessageDialog(this,
                        "Volunteer registered successfully!");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage());
            }
        }
    }

    private void addTask() {

        JTextField taskIdField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField volunteerIdField = new JTextField();
        JTextField scheduledDateField = new JTextField(LocalDate.now().toString());

        Object[] fields = {
                "Task ID:", taskIdField,
                "Description:", descriptionField,
                "Volunteer ID (optional):", volunteerIdField,
                "Scheduled Date (YYYY-MM-DD):", scheduledDateField
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Shelter Task",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            try {
                String taskId = taskIdField.getText().trim();
                String description = descriptionField.getText().trim();
                String volunteerId = volunteerIdField.getText().trim();
                if (volunteerId.isBlank()) {
                    volunteerId = null;
                }

                LocalDate scheduledDate;
                try {
                    scheduledDate = LocalDate.parse(scheduledDateField.getText().trim());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid date format. Please use YYYY-MM-DD.",
                            "Invalid Date",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                ShelterTask task = new ShelterTask(
                        taskId,
                        volunteerId,
                        description,
                        scheduledDate
                );

                boolean added = volunteerManager.addTask(task);

                if (!added) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Task could not be added. Check that the Task ID is unique and the Volunteer ID exists (or leave it blank).",
                            "Add Task Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                refreshTables();

                JOptionPane.showMessageDialog(this,
                        "Task added successfully!");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void completeTask() {

        int selectedRow =
                taskTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a task.");

            return;
        }

        String taskId = taskTableModel.getValueAt(
                selectedRow, 0
        ).toString();

        boolean completed = volunteerManager.completeTask(taskId);

        refreshTables();

        if (completed) {
            JOptionPane.showMessageDialog(this,
                    "Task marked as completed!");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Task could not be completed (it may already be completed or no longer exist).",
                    "Complete Task",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refreshData() {
        refreshTables();
    }

    private void refreshTables() {

        volunteerTableModel.setRowCount(0);
        taskTableModel.setRowCount(0);

        for (Volunteer v : volunteerManager.getAllVolunteers()) {

            volunteerTableModel.addRow(new Object[]{
                    v.getVolunteerId(),
                    v.getName(),
                    v.getPhone(),
                    v.getSkills(),
                    v.getAvailability()
            });
        }

        for (ShelterTask t : volunteerManager.getAllTasks()) {

            taskTableModel.addRow(new Object[]{
                    t.getTaskId(),
                    t.getDescription(),
                    t.getVolunteerId() == null ? "Unassigned" : t.getVolunteerId(),
                    t.getScheduledDate(),
                    t.getStatus()
            });
        }
    }
}
