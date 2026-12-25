
package pawcare.ui;

import pawcare.manager.InventoryManager;
import pawcare.model.ResourceItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/** Swing view for adding, updating, and removing shelter resources with low-stock row highlighting. */
public class ResourcePanel extends JPanel {

    private InventoryManager inventoryManager;
    private JTable resourceTable;
    private DefaultTableModel tableModel;
    private JLabel occupancyLabel;
    private JLabel lowStockLabel;

    public ResourcePanel(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        occupancyLabel = new JLabel();
        lowStockLabel = new JLabel();

        infoPanel.add(occupancyLabel);
        infoPanel.add(lowStockLabel);

        add(infoPanel, BorderLayout.NORTH);

        String[] columns = {
                "Item ID", "Name", "Category",
                "Quantity", "Min Threshold", "Stock Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resourceTable = new JTable(tableModel);
        resourceTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        // Custom renderer highlights low-stock rows unless the row is selected.
        resourceTable.setDefaultRenderer(
                Object.class,
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table, Object value,
                            boolean isSelected, boolean hasFocus,
                            int row, int column) {

                        Component component = super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus, row, column);

                        if (component instanceof JComponent) {
                            ((JComponent) component).setOpaque(true);
                        }

                        String status = table.getValueAt(row, 5).toString();

                        if (!isSelected) {
                            if (status.equals("Low Stock")) {
                                component.setBackground(new Color(255, 220, 220));
                            } else {
                                component.setBackground(Color.WHITE);
                            }
                        }

                        return component;
                    }
                });
        add(new JScrollPane(resourceTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton addButton = new JButton("Add Item");
        JButton updateButton = new JButton("Update Quantity");
        JButton removeButton = new JButton("Remove Item");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addItem());
        updateButton.addActionListener(e -> updateQuantity());
        removeButton.addActionListener(e -> removeItem());
        refreshButton.addActionListener(e -> refreshTable());

        refreshTable();
    }

    /** Repopulates the resource table and refreshes occupancy and low-stock labels. */
    public void refreshTable() {
        tableModel.setRowCount(0);

        ArrayList<ResourceItem> items = inventoryManager.getAllItems();

        for (ResourceItem item : items) {
            String status = item.isLowStock()
                    ? "Low Stock"
                    : "Available";

            Object[] row = {
                    item.getItemId(),
                    item.getName(),
                    item.getCategory(),
                    item.getQuantity(),
                    item.getMinThreshold(),
                    status
            };

            tableModel.addRow(row);
        }

        updateInformation();
    }

    /** Refreshes the table and status labels when PawCareGUI switches tabs. */
    public void refreshData() {
        refreshTable();
    }

    /** Updates the occupancy indicator and the list of low-stock item names. */
    private void updateInformation() {
        occupancyLabel.setText(
                "Shelter Occupancy: "
                        + inventoryManager.getCurrentOccupancy()
                        + " / "
                        + inventoryManager.getShelterCapacity());

        ArrayList<ResourceItem> lowStockItems = inventoryManager.getLowStockItems();

        if (lowStockItems.isEmpty()) {
            lowStockLabel.setText("Low-Stock Alerts: None");
        } else {
            StringBuilder message = new StringBuilder("Low-Stock Alerts: ");

            for (int i = 0; i < lowStockItems.size(); i++) {
                ResourceItem item = lowStockItems.get(i);

                message.append(item.getName())
                        .append(" (")
                        .append(item.getQuantity())
                        .append(")");

                if (i < lowStockItems.size() - 1) {
                    message.append(", ");
                }
            }

            lowStockLabel.setText(message.toString());
        }
    }

    /** Prompts for a new validated resource item and adds it to inventory. */
    private void addItem() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField thresholdField = new JTextField();

        Object[] fields = {
                "Item ID:", idField,
                "Name:", nameField,
                "Category:", categoryField,
                "Quantity:", quantityField,
                "Minimum Threshold:", thresholdField
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Register New Resource",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please fill in all fields.");
            return;
        }
        if (quantityField.getText().trim().isEmpty()
                || thresholdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Quantity and threshold cannot be empty.");
            return;
        }

        try {
            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            int threshold = Integer.parseInt(
                    thresholdField.getText().trim());

            if (quantity < 0 || threshold < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Quantity and threshold cannot be negative.",
                        "Invalid Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (inventoryManager.findItem(id) != null) {
                JOptionPane.showMessageDialog(
                        this, "An item with this ID already exists.");
                return;
            }

            ResourceItem item = new ResourceItem(
                    id, name, category, quantity, threshold);

            inventoryManager.addItem(item);
            refreshTable();

            JOptionPane.showMessageDialog(
                    this, "Resource added successfully.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Quantity and threshold must be numbers.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage());
        }
    }

    /** Prompts for a non-negative quantity for the selected resource item. */
    private void updateQuantity() {
        int selectedRow = resourceTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a resource first.");
            return;
        }

        String itemId = tableModel.getValueAt(
                selectedRow, 0).toString();

        int currentQuantity = (int) tableModel.getValueAt(
                selectedRow, 3);

        String input = JOptionPane.showInputDialog(
                this,
                "Current quantity: " + currentQuantity
                        + "\nEnter the new quantity:",
                currentQuantity);

        if (input == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(input.trim());

            if (quantity < 0) {
                JOptionPane.showMessageDialog(
                        this, "Quantity cannot be negative.");
                return;
            }

            inventoryManager.updateQuantity(itemId, quantity);
            refreshTable();

            JOptionPane.showMessageDialog(
                    this, "Quantity updated successfully.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Please enter a valid number.");
        }
    }

    /** Removes the selected resource item after confirmation. */
    private void removeItem() {
        int selectedRow = resourceTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a resource first.");
            return;
        }

        String itemId = tableModel.getValueAt(
                selectedRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to remove this item?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            inventoryManager.removeItem(itemId);
            refreshTable();

            JOptionPane.showMessageDialog(
                    this, "Resource removed successfully.");
        }
    }
}
