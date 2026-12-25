
package pawcare.ui;

import pawcare.manager.AnimalRegistry;
import pawcare.manager.AdoptionManager;
import pawcare.manager.VolunteerManager;
import pawcare.manager.InventoryManager;
import pawcare.manager.ReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Main application window; wires the shared managers into six Swing tab panels and refreshes them on tab changes. */
public class PawCareGUI extends JFrame {

    private JTabbedPane tabbedPane;

    // Shared managers used by the different GUI panels
    private AnimalRegistry animalRegistry;
    private AdoptionManager adoptionManager;
    private VolunteerManager volunteerManager;
    private InventoryManager inventoryManager;

    // GUI panels
    private DashboardPanel dashboardPanel;
    private AnimalPanel animalPanel;
    private MedicalPanel medicalPanel;
    private AdoptionPanel adoptionPanel;
    private VolunteerPanel volunteerPanel;
    private ResourcePanel resourcePanel;

    // UI colors
    private final Color DARK_BLUE = new Color(35, 55, 75);
    private final Color LIGHT_BACKGROUND = new Color(245, 247, 250);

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

        setTitle("PawCare - Animal Rescue & Shelter Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Set minimum and starting window sizes
        setMinimumSize(new Dimension(950, 650));
        setSize(1150, 750);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // Add the top header
        add(createHeader(), BorderLayout.NORTH);

        // Create and style the tabs
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.setBackground(LIGHT_BACKGROUND);
        tabbedPane.setBorder(
                new EmptyBorder(8, 12, 8, 12));

        // Connect all six panels
        dashboardPanel = new DashboardPanel(reportGenerator);
        tabbedPane.addTab("Dashboard", dashboardPanel);

        tabbedPane.addTab("Animals", createAnimalsPanel());
        tabbedPane.addTab("Medical", createMedicalPanel());
        tabbedPane.addTab("Adoptions", createAdoptionsPanel());
        tabbedPane.addTab("Volunteers", createVolunteersPanel());
        tabbedPane.addTab("Resources", createResourcesPanel());

        // Refresh panels when switching tabs
        tabbedPane.addChangeListener(e -> refreshAllPanels());

        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    // Creates the application header
    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_BLUE);

        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel title = new JLabel(
                "PawCare — Animal Rescue & Shelter Management");

        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Helping rescued animals find care, safety, and loving homes");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(210, 220, 230));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(
                new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        textPanel.setBackground(DARK_BLUE);
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    private JPanel createAnimalsPanel() {
        animalPanel = new AnimalPanel(animalRegistry, inventoryManager);
        return animalPanel;
    }

    private JPanel createMedicalPanel() {
        medicalPanel = new MedicalPanel(animalRegistry);
        return medicalPanel;
    }

    private JPanel createAdoptionsPanel() {
        adoptionPanel = new AdoptionPanel(adoptionManager, animalRegistry);
        return adoptionPanel;
    }

    private JPanel createVolunteersPanel() {
        volunteerPanel = new VolunteerPanel(volunteerManager);
        return volunteerPanel;
    }

    private JPanel createResourcesPanel() {
        resourcePanel = new ResourcePanel(inventoryManager);
        return resourcePanel;
    }

    /** Refreshes the dashboard's metrics and alerts. */
    public void refreshDashboard() {
        if (dashboardPanel != null) {
            dashboardPanel.refreshData();
        }
    }

    /** Synchronizes occupancy and refreshes every tab panel. */
    public void refreshAllPanels() {

        if (inventoryManager != null && animalRegistry != null) {
            inventoryManager.setCurrentOccupancy(
                    animalRegistry.countByAvailability(true));
        }

        if (dashboardPanel != null) {
            dashboardPanel.refreshData();
        }

        if (animalPanel != null) {
            animalPanel.refreshData();
        }

        if (medicalPanel != null) {
            medicalPanel.refreshData();
        }

        if (adoptionPanel != null) {
            adoptionPanel.refreshData();
        }

        if (volunteerPanel != null) {
            volunteerPanel.refreshData();
        }

        if (resourcePanel != null) {
            resourcePanel.refreshData();
        }
    }
}
