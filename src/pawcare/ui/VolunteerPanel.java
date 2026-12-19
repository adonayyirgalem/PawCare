
package pawcare.ui;

import pawcare.model.*;
import pawcare.manager.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;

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
                new String[]{"Task ID", "Task", "Volunteer", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(taskTableModel);

        // Highlight task status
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

    // REGISTER VOLUNTEER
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

                volunteerManager.registerVolunteer(volunteer);

                refreshTables();

                JOptionPane.showMessageDialog(
                        this,
                        "Volunteer registered successfully!"
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error: " + ex.getMessage()
                );
            }
        }
    }

    // DELETE VOLUNTEER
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

                volunteerManager.removeVolunteer(volunteerId);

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

    // ADD TASK
    private void addTask() {

        JTextField taskIdField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField volunteerIdField = new JTextField();
        JTextField scheduledDateField = new JTextField(LocalDate.now().toString());

        // Automatically fill today's date
        JTextField dateField =
                new JTextField(LocalDate.now().toString());

        Object[] fields = {
                "Task ID:", taskId,
                "Task Name:", taskName,
                "Volunteer ID:", volunteerId
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add Shelter Task",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            try {

                // Adapt this constructor to your ShelterTask class
                ShelterTask task = new ShelterTask(
                        taskId.getText().trim(),
                        taskName.getText().trim(),
                        volunteerId.getText().trim(), null
                );

                // Replace with your actual manager method
                volunteerManager.addTask(task);

                refreshTables();

                JOptionPane.showMessageDialog(
                        this,
                        "Task added successfully!"
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage());
            }
        }
    }

    // COMPLETE TASK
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

        // Replace with your actual manager method
        volunteerManager.markTaskCompleted(taskId);

            refreshTables();

        JOptionPane.showMessageDialog(this,
                "Task marked as completed!");
    }

    private void refreshTables() {

        volunteerTableModel.setRowCount(0);
        taskTableModel.setRowCount(0);

        // Replace these methods with your manager's actual methods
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
                    t.getTaskId(),
                    t.getVolunteerId(),
                    t.getStatus()
            });
        }
    }
}
