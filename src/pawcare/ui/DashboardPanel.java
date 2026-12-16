
package pawcare.ui;

import pawcare.manager.ReportGenerator;
import pawcare.model.ResourceItem;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class DashboardPanel extends JPanel {

    private ReportGenerator reportGenerator;

    // Labels that display the shelter statistics
    private JLabel totalRescuedLabel;
    private JLabel availableLabel;
    private JLabel adoptedLabel;
    private JLabel pendingLabel;
    private JLabel occupancyLabel;
    private JLabel lowStockLabel;

    // Area used to display low-stock item details
    private JTextArea lowStockArea;

    // Refresh button
    private JButton refreshButton;

    // Constructor receives ReportGenerator
    public DashboardPanel(ReportGenerator reportGenerator) {

        if (reportGenerator == null) {
            throw new IllegalArgumentException(
                    "ReportGenerator cannot be null.");
        }

        this.reportGenerator = reportGenerator;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Dashboard heading
        JLabel heading = new JLabel("PawCare Dashboard",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 26));

        add(heading, BorderLayout.NORTH);

        // Panel containing the six statistics
        JPanel statisticsPanel = new JPanel(new GridLayout(2, 3, 15, 15));

        totalRescuedLabel = new JLabel("Total Rescued: 0");
        availableLabel = new JLabel("Available: 0");
        adoptedLabel = new JLabel("Adopted: 0");
        pendingLabel = new JLabel("Pending Applications: 0");
        occupancyLabel = new JLabel("Occupancy: 0%");
        lowStockLabel = new JLabel("Low-Stock Items: 0");

        // Add the statistics to the panel
        statisticsPanel.add(createMetricPanel(totalRescuedLabel));
        statisticsPanel.add(createMetricPanel(availableLabel));
        statisticsPanel.add(createMetricPanel(adoptedLabel));
        statisticsPanel.add(createMetricPanel(pendingLabel));
        statisticsPanel.add(createMetricPanel(occupancyLabel));
        statisticsPanel.add(createMetricPanel(lowStockLabel));

        // Low-stock details section
        lowStockArea = new JTextArea(8, 30);
        lowStockArea.setEditable(false);
        lowStockArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(lowStockArea);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(statisticsPanel, BorderLayout.NORTH);

        JLabel lowStockHeading = new JLabel("Low-Stock Alerts");
        lowStockHeading.setFont(new Font("Arial", Font.BOLD, 17));

        JPanel lowStockPanel = new JPanel(new BorderLayout(5, 5));
        lowStockPanel.add(lowStockHeading, BorderLayout.NORTH);
        lowStockPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(lowStockPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Refresh button
        refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> refreshData());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Load the initial dashboard information
        refreshData();
    }

    // Creates a panel for each statistic
    private JPanel createMetricPanel(JLabel label) {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        label.setFont(new Font("Arial", Font.BOLD, 16));

        panel.add(label);

        return panel;
    }

    // Updates all dashboard information
    public void refreshData() {

        try {

            int total = reportGenerator.getTotalRescuedAnimals();

            int available = reportGenerator.getAvailableAnimals();

            int adopted = reportGenerator.getAdoptedAnimals();

            int pending = reportGenerator.getPendingApplications();

            int currentOccupancy = reportGenerator.getCurrentOccupancy();

            int capacity = reportGenerator.getShelterCapacity();

            double occupancy = reportGenerator.getOccupancyPercentage();

            ArrayList<ResourceItem> lowStockItems =
                    reportGenerator.getLowStockItems();

            // Update the statistics
            totalRescuedLabel.setText("Total Rescued: " + total);

            availableLabel.setText("Available: " + available);

            adoptedLabel.setText("Adopted: " + adopted);

            pendingLabel.setText("Pending Applications: " + pending);

            occupancyLabel.setText(
                    String.format("Occupancy: %.2f%% (%d/%d)",
                            occupancy, currentOccupancy, capacity));

            lowStockLabel.setText(
                    "Low-Stock Items: " + lowStockItems.size());

            // Display low-stock item details
            lowStockArea.setText("");

            if (lowStockItems.isEmpty()) {

                lowStockArea.setText("No low-stock items.");

            } else {

                for (ResourceItem item : lowStockItems) {

                    lowStockArea.append(
                            "Item: " + item.getName()
                            + " | Quantity: " + item.getQuantity()
                            + " | Minimum: " + item.getMinThreshold()
                            + "\n");
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to refresh dashboard: " + ex.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
