package pawcare.ui;

import javax.swing.*;
import java.awt.*;

public class PawCareGUI extends JFrame {

    private JTabbedPane tabbedPane;

    public PawCareGUI() {
        setTitle("PawCare - Animal Shelter Management System");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();

        // Add the 6 required starter tabs
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Animals", createAnimalsPanel());
        tabbedPane.addTab("Medical", createMedicalPanel());
        tabbedPane.addTab("Adoptions", createAdoptionsPanel());
        tabbedPane.addTab("Volunteers", createVolunteersPanel());
        tabbedPane.addTab("Resources", createResourcesPanel());

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createDashboardPanel() {
        return createStarterPanel("Dashboard", "Shelter overview, occupancy, and low-stock alerts will appear here.");
    }

    private JPanel createAnimalsPanel() {
        return createStarterPanel("Animals", "Animal registry, intake, and search controls will appear here.");
    }

    private JPanel createMedicalPanel() {
        return createStarterPanel("Medical", "Medical history and treatment records will appear here.");
    }

    private JPanel createAdoptionsPanel() {
        return createStarterPanel("Adoptions", "Adopter profiles, matching, and applications will appear here.");
    }

    private JPanel createVolunteersPanel() {
        return createStarterPanel("Volunteers", "Volunteer roster and scheduled shelter tasks will appear here.");
    }

    private JPanel createResourcesPanel() {
        return createStarterPanel("Resources", "Inventory items and low-stock thresholds will appear here.");
    }

    private JPanel createStarterPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.DARK_GRAY);

        JPanel centerBox = new JPanel(new GridLayout(2, 1, 0, 8));
        centerBox.add(titleLabel);
        centerBox.add(subtitleLabel);

        panel.add(centerBox, BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PawCareGUI::new);
    }
}