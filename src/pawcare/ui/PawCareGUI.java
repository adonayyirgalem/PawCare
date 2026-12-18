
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
    private MedicalPanel medicalPanel;
    private AdoptionPanel adoptionPanel;
    private VolunteerPanel volunteerPanel;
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

        tabbedPane.addTab("Animals", createAnimalsPanel());
        tabbedPane.addTab("Medical", createMedicalPanel());
        tabbedPane.addTab("Adoptions", createAdoptionsPanel());
        tabbedPane.addTab("Volunteers", createVolunteersPanel());
        tabbedPane.addTab("Resources", createResourcesPanel());

        tabbedPane.addChangeListener(e -> refreshAllPanels());

        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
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

    // Refreshes the dashboard when requested
    public void refreshDashboard() {
        if (dashboardPanel != null) {
            dashboardPanel.refreshData();
        }
    }

    public void refreshAllPanels() {
        if (inventoryManager != null && animalRegistry != null) {
            inventoryManager.setCurrentOccupancy(animalRegistry.countByAvailability(true));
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
