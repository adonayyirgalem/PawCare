
package pawcare.ui;

import pawcare.manager.ReportGenerator;
import pawcare.model.ResourceItem;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/** Summary view showing shelter metrics, occupancy progress, low-stock alerts, and the full report dialog. */
public class DashboardPanel extends JPanel {

    private ReportGenerator reportGenerator;

    private JLabel totalRescuedLabel;
    private JLabel availableLabel;
    private JLabel adoptedLabel;
    private JLabel pendingLabel;
    private JLabel occupancyLabel;
    private JLabel lowStockLabel;

    private JTextArea lowStockArea;
    private JProgressBar occupancyBar;
    private JButton refreshButton;
    private JButton viewReportButton;

    // Dashboard colors
    private final Color BLUE = new Color(55, 125, 190);
    private final Color GREEN = new Color(65, 155, 105);
    private final Color ORANGE = new Color(225, 155, 55);
    private final Color RED = new Color(195, 75, 65);
    private final Color LIGHT_BACKGROUND = new Color(245, 247, 250);

    public DashboardPanel(ReportGenerator reportGenerator) {

        if (reportGenerator == null) {
            throw new IllegalArgumentException(
                    "ReportGenerator cannot be null.");
        }

        this.reportGenerator = reportGenerator;

        setLayout(new BorderLayout(15, 15));
        setBackground(LIGHT_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Dashboard heading
        JLabel heading = new JLabel(
                "PawCare Dashboard", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(45, 65, 85));

        add(heading, BorderLayout.NORTH);

        // Statistics cards
        JPanel statisticsPanel = new JPanel(
                new GridLayout(2, 3, 15, 15));
        statisticsPanel.setBackground(LIGHT_BACKGROUND);

        totalRescuedLabel = new JLabel("0");
        availableLabel = new JLabel("0");
        adoptedLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        occupancyLabel = new JLabel("0%");
        lowStockLabel = new JLabel("0");

        statisticsPanel.add(
                createMetricPanel("Total Rescued",
                        totalRescuedLabel, BLUE));

        statisticsPanel.add(
                createMetricPanel("Available Animals",
                        availableLabel, GREEN));

        statisticsPanel.add(
                createMetricPanel("Adopted Animals",
                        adoptedLabel, BLUE));

        statisticsPanel.add(
                createMetricPanel("Pending Applications",
                        pendingLabel, ORANGE));

        statisticsPanel.add(
                createMetricPanel("Shelter Occupancy",
                        occupancyLabel, BLUE));

        statisticsPanel.add(
                createMetricPanel("Low-Stock Items",
                        lowStockLabel, RED));

        // Main content area
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(
                new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(LIGHT_BACKGROUND);

        centerPanel.add(statisticsPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        // Occupancy progress bar
        JPanel progressPanel = new JPanel(new BorderLayout(10, 8));
        progressPanel.setBackground(Color.WHITE);
        progressPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 225)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        JLabel progressHeading = new JLabel("Shelter Capacity");
        progressHeading.setFont(
                new Font("Arial", Font.BOLD, 15));

        occupancyBar = new JProgressBar(0, 100);
        occupancyBar.setValue(0);
        occupancyBar.setStringPainted(true);
        occupancyBar.setString("0%");
        occupancyBar.setPreferredSize(new Dimension(300, 24));
        occupancyBar.setForeground(GREEN);

        progressPanel.add(progressHeading, BorderLayout.NORTH);
        progressPanel.add(occupancyBar, BorderLayout.CENTER);

        centerPanel.add(progressPanel);
        centerPanel.add(Box.createVerticalStrut(15));

        // Low-stock alert section
        JLabel lowStockHeading = new JLabel("Low-Stock Alerts");
        lowStockHeading.setFont(
                new Font("Arial", Font.BOLD, 17));

        lowStockArea = new JTextArea(5, 30);
        lowStockArea.setEditable(false);
        lowStockArea.setLineWrap(true);
        lowStockArea.setWrapStyleWord(true);
        lowStockArea.setFont(
                new Font("Arial", Font.PLAIN, 13));
        lowStockArea.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(lowStockArea);

        JPanel lowStockPanel = new JPanel(new BorderLayout(5, 8));
        lowStockPanel.setBackground(Color.WHITE);
        lowStockPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(215, 220, 225)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));

        lowStockPanel.add(lowStockHeading, BorderLayout.NORTH);
        lowStockPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(lowStockPanel);

        add(centerPanel, BorderLayout.CENTER);

        // Action buttons
        refreshButton = new JButton("Refresh");
        refreshButton.setFont(
                new Font("Arial", Font.BOLD, 13));
        refreshButton.addActionListener(e -> refreshData());

        viewReportButton = new JButton("View Full Report");
        viewReportButton.setFont(
                new Font("Arial", Font.BOLD, 13));
        viewReportButton.addActionListener(e -> showFullReport());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(LIGHT_BACKGROUND);
        buttonPanel.add(refreshButton);
        buttonPanel.add(viewReportButton);

        add(buttonPanel, BorderLayout.SOUTH);

        refreshData();
    }

    /** Displays the complete shelter report generated by {@link ReportGenerator}. */
    private void showFullReport() {
        try {
            JTextArea reportArea = new JTextArea(
                    reportGenerator.generateFullReport());
            reportArea.setEditable(false);
            reportArea.setLineWrap(true);
            reportArea.setWrapStyleWord(true);
            reportArea.setFont(
                    new Font("Monospaced", Font.PLAIN, 12));
            reportArea.setCaretPosition(0);

            JScrollPane reportScrollPane =
                    new JScrollPane(reportArea);
            reportScrollPane.setPreferredSize(
                    new Dimension(700, 450));

            JOptionPane.showMessageDialog(
                    this,
                    reportScrollPane,
                    "Full Shelter Report",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to generate report: " + ex.getMessage(),
                    "Report Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Builds a bordered statistic card with an accent color and value label. */
    private JPanel createMetricPanel(
            String title, JLabel valueLabel, Color accent) {

        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 5, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 230)),
                        BorderFactory.createEmptyBorder(
                                12, 15, 12, 15))));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
                new Font("Arial", Font.PLAIN, 13));
        titleLabel.setForeground(Color.DARK_GRAY);

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(accent);
        valueLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    /** Refreshes metric cards, occupancy progress, and low-stock alerts from the report generator. */
    public void refreshData() {

        try {

            int total = reportGenerator.getTotalRescuedAnimals();
            int available = reportGenerator.getAvailableAnimals();
            int adopted = reportGenerator.getAdoptedAnimals();
            int pending = reportGenerator.getPendingApplications();

            double occupancy =
                    reportGenerator.getOccupancyPercentage();

            ArrayList<ResourceItem> lowStockItems =
                    reportGenerator.getLowStockItems();

            // Update statistic cards
            totalRescuedLabel.setText(String.valueOf(total));
            availableLabel.setText(String.valueOf(available));
            adoptedLabel.setText(String.valueOf(adopted));
            pendingLabel.setText(String.valueOf(pending));

            occupancyLabel.setText(
                    String.format("%.1f%%", occupancy));

            lowStockLabel.setText(
                    String.valueOf(lowStockItems.size()));

            // Update progress bar
            int progress = (int) Math.round(occupancy);
            progress = Math.max(0, Math.min(100, progress));

            occupancyBar.setValue(progress);
            occupancyBar.setString(progress + "%");

            occupancyBar.setForeground(
                    progress >= 90 ? RED :
                    progress >= 70 ? ORANGE : GREEN);

            // Update low-stock alerts
            lowStockArea.setText("");

            if (lowStockItems.isEmpty()) {

                lowStockArea.setText(
                        "All stocked! No low-stock items.");

                lowStockArea.setBackground(
                        new Color(225, 245, 230));

                lowStockArea.setForeground(
                        new Color(35, 115, 65));

            } else {

                lowStockArea.setBackground(
                        new Color(255, 240, 220));

                lowStockArea.setForeground(
                        new Color(155, 75, 30));

                lowStockArea.append(
                        "WARNING: Some items need restocking.\n\n");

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
                    "Unable to refresh dashboard: "
                            + ex.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
