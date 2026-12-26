
package pawcare.ui;

import pawcare.model.*;
import pawcare.manager.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Swing view for volunteer registration and shelter task management (filtering, assignment, completion). */
public class VolunteerPanel extends JPanel {

    private VolunteerManager volunteerManager;

    private JTable volunteerTable;
    private JTable taskTable;

    private DefaultTableModel volunteerTableModel;
    private DefaultTableModel taskTableModel;

    private JComboBox<String> taskFilter;

    public VolunteerPanel(VolunteerManager volunteerManager) {

        this.volunteerManager = volunteerManager;

        setLayout(new BorderLayout(10, 10));

        JTabbedPane tabs = new JTabbedPane();

        // VOLUNTEER TAB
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

        JPanel volunteerButtons = new JPanel();

        JButton registerButton = new JButton("Register Volunteer");
        JButton deleteButton = new JButton("Delete Volunteer");

        volunteerButtons.add(registerButton);
        volunteerButtons.add(deleteButton);

        volunteerPanel.add(volunteerButtons, BorderLayout.SOUTH);

        // TASK TAB
        JPanel taskPanel = new JPanel(new BorderLayout(5, 5));

        taskTableModel = new DefaultTableModel(
                new String[]{
                        "Task ID", "Description", "Volunteer ID",
                        "Scheduled Date", "Status"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(taskTableModel);

        // Custom renderer color-codes the Status column (Completed vs. Pending).
        taskTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {

                        Component component =
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        if (component instanceof JComponent) {
                            ((JComponent) component).setOpaque(true);
                        }

                        if (!isSelected) {

                            if ("Completed".equals(value)) {
                                component.setBackground(
                                        new Color(200, 240, 210)
                                );
                                component.setForeground(
                                        new Color(20, 100, 40)
                                );

                            } else {
                                component.setBackground(
                                        new Color(255, 240, 190)
                                );
                                component.setForeground(
                                        new Color(130, 90, 0)
                                );
                            }
                        }

                        return component;
                    }
                });

        taskPanel.add(
                new JScrollPane(taskTable),
                BorderLayout.CENTER
        );

        // TASK FILTER
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filterPanel.add(new JLabel("Filter Tasks:"));

        taskFilter = new JComboBox<>(
                new String[]{"All Tasks", "Pending Tasks"}
        );

        filterPanel.add(taskFilter);

        taskPanel.add(filterPanel, BorderLayout.NORTH);

        // TASK BUTTONS
        JPanel taskButtons = new JPanel();

        JButton addTaskButton = new JButton("Add Task");
        JButton completeButton = new JButton("Mark Completed");
        JButton assignButton = new JButton("Reassign Task");

        taskButtons.add(addTaskButton);
        taskButtons.add(completeButton);
        taskButtons.add(assignButton);

        taskPanel.add(taskButtons, BorderLayout.SOUTH);

        tabs.addTab("Volunteers", volunteerPanel);
        tabs.addTab("Shelter Tasks", taskPanel);

        add(tabs, BorderLayout.CENTER);

        // BUTTON ACTIONS
        registerButton.addActionListener(e -> registerVolunteer());
        deleteButton.addActionListener(e -> deleteVolunteer());
        addTaskButton.addActionListener(e -> addTask());
        completeButton.addActionListener(e -> completeTask());
        assignButton.addActionListener(e -> reassignTask());

        taskFilter.addActionListener(e -> refreshTables());

        refreshTables();
    }

    /** Prompts for a new volunteer's details and registers them. */
    private void registerVolunteer() {

        JTextField id =
                new JTextField(volunteerManager.generateNextVolunteerId());
        id.setEditable(false);
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        phone.setToolTipText("Enter exactly 10 digits (e.g., 0911223344)");
        JTextField skills = new JTextField();
        JTextField availability = new JTextField();

        Object[] fields = {
                "Volunteer ID (auto-assigned):", id,
                "Name:", name,
                "Phone (10 digits):", phone,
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

                String phoneNumber = phone.getText().trim();
                if (!phoneNumber.matches("\\d{10}")) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Phone number must be exactly 10 digits (e.g., 0911223344).",
                            "Invalid Phone Number",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String volunteerId = volunteerManager.generateNextVolunteerId();

                Volunteer volunteer = new Volunteer(
                        volunteerId,
                        name.getText().trim(),
                        phoneNumber,
                        skills.getText().trim(),
                        availability.getText().trim()
                );

                boolean registered =
                        volunteerManager.registerVolunteer(volunteer);

                if (!registered) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Unable to register volunteer.",
                            "Registration Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                refreshTables();

                JOptionPane.showMessageDialog(
                        this,
                        "Volunteer registered successfully! ID: " + volunteerId
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error: " + ex.getMessage()
                );
            }
        }
    }

    /** Deletes the selected volunteer after confirmation. */
    private void deleteVolunteer() {

        int selectedRow = volunteerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a volunteer to delete."
            );
            return;
        }

        selectedRow = volunteerTable.convertRowIndexToModel(selectedRow);

        String volunteerId = volunteerTableModel.getValueAt(
                selectedRow, 0
        ).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete volunteer "
                        + volunteerId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {

                boolean deleted =
                        volunteerManager.removeVolunteer(volunteerId);

                if (!deleted) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Unable to delete volunteer " + volunteerId + ".",
                            "Delete Failed",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                refreshTables();

                JOptionPane.showMessageDialog(
                        this,
                        "Volunteer deleted successfully!"
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error: " + ex.getMessage()
                );
            }
        }
    }

    /** Prompts for a dated shelter task and adds it for an optional volunteer ID. */
    private void addTask() {

        JTextField taskIdField =
                new JTextField(volunteerManager.generateNextTaskId());
        taskIdField.setEditable(false);
        JTextField descriptionField = new JTextField();
        JTextField volunteerIdField = new JTextField();
        JTextField scheduledDateField =
                new JTextField(LocalDate.now().toString());

        Object[] fields = {
                "Task ID (auto-assigned):", taskIdField,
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

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            LocalDate scheduledDate =
                    LocalDate.parse(scheduledDateField.getText().trim());

            String volunteerId = volunteerIdField.getText().trim();
            if (volunteerId.isEmpty()) {
                volunteerId = null;
            }

            String taskId = volunteerManager.generateNextTaskId();

            ShelterTask task = new ShelterTask(
                    taskId,
                    volunteerId,
                    descriptionField.getText().trim(),
                    scheduledDate
            );

            boolean added = volunteerManager.addTask(task);

            if (!added) {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to add task. Check the task ID and volunteer ID.",
                        "Add Task Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            descriptionField.setText("");
            volunteerIdField.setText("");
            scheduledDateField.setText(LocalDate.now().toString());

            refreshTables();

            JOptionPane.showMessageDialog(
                    this,
                    "Task added successfully! ID: " + taskId
            );

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date format. Please use YYYY-MM-DD.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Reassigns the selected task to a registered volunteer chosen from a dialog. */
    private void reassignTask() {

        int selectedRow = taskTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task to reassign."
            );
            return;
        }

        selectedRow = taskTable.convertRowIndexToModel(selectedRow);

        String taskId = taskTableModel.getValueAt(
                selectedRow, 0
        ).toString();

        List<Volunteer> volunteers =
                volunteerManager.getAllVolunteers();

        if (volunteers.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Register a volunteer before reassigning a task.",
                    "No Volunteers",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] volunteerIds = new String[volunteers.size()];
        String[] choices = new String[volunteers.size()];

        for (int i = 0; i < volunteers.size(); i++) {
            Volunteer volunteer = volunteers.get(i);
            volunteerIds[i] = volunteer.getVolunteerId();
            choices[i] = volunteer.getVolunteerId()
                    + " - " + volunteer.getName();
        }

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select the new volunteer for task " + taskId + ":",
                "Reassign Task",
                JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                choices[0]
        );

        if (selected == null) {
            return;
        }

        String newVolunteerId = null;

        for (int i = 0; i < choices.length; i++) {
            if (choices[i].equals(selected)) {
                newVolunteerId = volunteerIds[i];
                break;
            }
        }

        boolean assigned =
                volunteerManager.assignTask(taskId, newVolunteerId);

        if (!assigned) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to reassign task " + taskId + ".",
                    "Reassignment Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshTables();

        JOptionPane.showMessageDialog(
                this,
                "Task reassigned successfully!"
        );
    }

    /** Marks the selected task as completed. */
    private void completeTask() {

        int selectedRow = taskTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task."
            );
            return;
        }

        selectedRow = taskTable.convertRowIndexToModel(selectedRow);

        String taskId = taskTableModel.getValueAt(
                selectedRow, 0
        ).toString();

        boolean completed =
                volunteerManager.markTaskCompleted(taskId);

        if (!completed) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to mark task " + taskId
                            + " as completed. It may already be completed.",
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshTables();

        JOptionPane.showMessageDialog(this,
                "Task marked as completed!");
    }

    /** Repopulates both tables, applying the pending-task filter when selected. */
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

        // Refresh task table
        for (ShelterTask t : volunteerManager.getAllTasks()) {

            boolean completed = t.isCompleted();

            // Pending task filter
            if ("Pending Tasks".equals(taskFilter.getSelectedItem())
                    && completed) {
                continue;
            }

            taskTableModel.addRow(new Object[]{
                    t.getTaskId(),
                    t.getDescription(),
                    t.getVolunteerId() == null
                            ? "Unassigned" : t.getVolunteerId(),
                    t.getScheduledDate(),
                    t.getStatus()
            });
        }
    }

    /** Refreshes both tables when PawCareGUI switches tabs. */
    public void refreshData() {
        refreshTables();
    }
}
