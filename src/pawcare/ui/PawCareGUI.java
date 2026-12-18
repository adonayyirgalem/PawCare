
package pawcare.ui;

import pawcare.manager.AnimalRegistry;
import pawcare.manager.AdoptionManager;
import pawcare.manager.VolunteerManager;
import pawcare.manager.InventoryManager;
import pawcare.manager.ReportGenerator;

import javax.swing.*;
import java.awt.*;

public class PawCareGUI extends JFrame {

    private JTabbedPane tabbedPane;

    // Shared managers used by the different GUI panels
    private AnimalRegistry animalRegistry;
    private AdoptionManager adoptionManager;
    private VolunteerManager volunteerManager;
    private InventoryManager inventoryManager;
    private ReportGenerator reportGenerator;

    // GUI panels
    private DashboardPanel dashboardPanel;
    private AnimalPanel animalPanel;
    private AdoptionPanel adoptionPanel;
    private ResourcePanel resourcePanel;

    // Constructor receives all five shared managers
    public PawCareGUI(
            AnimalRegistry animalRegistry,
            AdoptionManager adoptionManager,
            VolunteerManager volunteerManager,
            InventoryManager inventoryManager,
            ReportGenerator reportGenerator) {

        this.animalRegistry = animalRegistry;
        this.adoptionManager = adoptionManager;
        this.volunteerManager = volunteerManager;
        this.inventoryManager = inventoryManager;
        this.reportGenerator = reportGenerator;

        setTitle("PawCare - Animal Shelter Management System");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();

        // Connect the actual DashboardPanel
        dashboardPanel = new DashboardPanel(reportGenerator);

        tabbedPane.addTab("Dashboard", dashboardPanel);

        // Other tabs remain starter panels until teammates' panels are ready
        tabbedPane.addTab("Animals", createAnimalsPanel());
        tabbedPane.addTab("Medical", createMedicalPanel());
        tabbedPane.addTab("Adoptions", createAdoptionsPanel());
        tabbedPane.addTab("Volunteers", createVolunteersPanel());
        tabbedPane.addTab("Resources", createResourcesPanel());

        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createAnimalsPanel() {
        animalPanel = new AnimalPanel(animalRegistry);
        return animalPanel;

    }

    private JPanel createMedicalPanel() {
        return createStarterPanel("Medical",
                "Medical history and treatment records will appear here.");
    }

    private JPanel createAdoptionsPanel() {
        adoptionPanel = new AdoptionPanel(adoptionManager, animalRegistry);
        return adoptionPanel;
    }

    private JPanel createVolunteersPanel() {
        return createStarterPanel("Volunteers",
                "Volunteer roster and scheduled shelter tasks will appear here.");
    }

    private JPanel createResourcesPanel() {
        resourcePanel = new ResourcePanel(inventoryManager);
        return resourcePanel;
    }

    // Creates a temporary panel until the actual panel is connected
    private JPanel createStarterPanel(String title, String subtitle) {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.CENTER);

        subtitleLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        subtitleLabel.setForeground(Color.DARK_GRAY);

        JPanel centerBox = new JPanel(
                new GridLayout(2, 1, 0, 8));

        centerBox.add(titleLabel);
        centerBox.add(subtitleLabel);

        panel.add(centerBox, BorderLayout.CENTER);

        return panel;
    }

    // Refreshes the dashboard when requested
    public void refreshDashboard() {
        dashboardPanel.refreshData();
    }

    public void refreshAllPanels() {
        dashboardPanel.refreshData();
        animalPanel.refreshData();
        adoptionPanel.refreshData();
        resourcePanel.refreshData();
    }
}
