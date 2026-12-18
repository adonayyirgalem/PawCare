
package pawcare.ui;

import pawcare.model.*;
import pawcare.manager.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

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
        );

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
                new String[]{"Task ID", "Task", "Volunteer", "Status"},
                0
        );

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

        JTextField taskId = new JTextField();
        JTextField taskName = new JTextField();
        JTextField volunteerId = new JTextField();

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

                JOptionPane.showMessageDialog(this,
                        "Task added successfully!");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(this,
                        "Error: " + ex.getMessage());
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

        for (ShelterTask t : volunteerManager.getAllTasks()) {

            taskTableModel.addRow(new Object[]{
                    t.getTaskId(),
                    t.getTaskId(),
                    t.getVolunteerId(),
                    t.getStatus()
            });
        }
    }
}
