package com.freshmart.ui;

import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;
import com.freshmart.service.ID2703125_CustomerService;
import com.freshmart.service.ID2703125_OrderService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ID2703125_OrderHistoryPanel extends JPanel {

    private static final Color PRIMARY = new Color(18, 51, 62);
    private static final Color BACKGROUND = new Color(245, 247, 248);
    private final ID2703125_OrderService orderService;
    private final ID2703125_CustomerService customerService;

    private JTextField searchField;
    private JComboBox<CustomerFilter> customerFilter;
    private JComboBox<String> statusFilter;
    private DefaultTableModel tableModel;
    private JTable orderTable;
    private JLabel countLabel;

    public ID2703125_OrderHistoryPanel(
            ID2703125_OrderService orderService,
            ID2703125_CustomerService customerService) {
        if (orderService == null || customerService == null) {
            throw new IllegalArgumentException("Order and customer services are required.");
        }
        this.orderService = orderService;
        this.customerService = customerService;

        setLayout(new BorderLayout(12, 12));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(22, 22, 22, 22));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        refreshCustomers();
        refreshOrders();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setOpaque(false);

        JLabel title = new JLabel("Order History");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(PRIMARY);
        countLabel = new JLabel("Total Orders: 0");
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));
        countLabel.setForeground(PRIMARY);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(countLabel, BorderLayout.EAST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filters.setBackground(Color.WHITE);
        filters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 228)),
                new EmptyBorder(8, 8, 8, 8)));

        searchField = new JTextField(16);
        searchField.setToolTipText("Search by Order ID or customer name");

        customerFilter = new JComboBox<>();
        customerFilter.setPreferredSize(new Dimension(190, 30));

        statusFilter = new JComboBox<>(new String[]{
                "All Statuses", "PLACED", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"
        });

        JButton searchButton = createButton("Search");
        searchButton.addActionListener(e -> refreshOrders());

        JButton resetButton = createButton("Reset Filters");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            customerFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            refreshOrders();
        });

        filters.add(new JLabel("Search:"));
        filters.add(searchField);
        filters.add(new JLabel("Customer:"));
        filters.add(customerFilter);
        filters.add(new JLabel("Status:"));
        filters.add(statusFilter);
        filters.add(searchButton);
        filters.add(resetButton);

        panel.add(titleRow, BorderLayout.NORTH);
        panel.add(filters, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 228)));

        tableModel = new DefaultTableModel(new Object[]{
                "Order ID", "Customer", "Contact Number", "Delivery Date",
                "Time Slot", "Product Total (LKR)", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(tableModel);
        orderTable.setRowHeight(30);
        orderTable.setFont(new Font("Arial", Font.PLAIN, 12));
        orderTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        orderTable.getTableHeader().setBackground(new Color(232, 238, 240));
        orderTable.getTableHeader().setForeground(PRIMARY);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.setFillsViewportHeight(true);

        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setOpaque(false);

        JButton detailsButton = createButton("View Order Details");
        detailsButton.addActionListener(e -> showSelectedOrderDetails());

        JButton refreshButton = createButton("Refresh");
        refreshButton.addActionListener(e -> {
            refreshCustomers();
            refreshOrders();
        });

        panel.add(detailsButton);
        panel.add(refreshButton);
        return panel;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void refreshCustomers() {
        if (customerFilter == null) return;
        CustomerFilter selected = (CustomerFilter) customerFilter.getSelectedItem();
        String selectedId = selected == null ? null : selected.customerId;

        customerFilter.removeAllItems();
        customerFilter.addItem(new CustomerFilter(null, "All Customers"));

        for (ID2703125_Customer customer : customerService.getAllCustomers()) {
            customerFilter.addItem(new CustomerFilter(
                    customer.getCustomerId(),
                    customer.getFullName() + " (" + customer.getCustomerId() + ")"));
        }

        if (selectedId != null) {
            for (int i = 0; i < customerFilter.getItemCount(); i++) {
                if (selectedId.equals(customerFilter.getItemAt(i).customerId)) {
                    customerFilter.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    public void refreshOrders() {
        if (tableModel == null) return;

        tableModel.setRowCount(0);
        String keyword = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        CustomerFilter selectedCustomer =
                customerFilter == null ? null : (CustomerFilter) customerFilter.getSelectedItem();
        String customerId = selectedCustomer == null ? null : selectedCustomer.customerId;
        String selectedStatus = statusFilter == null
                ? "All Statuses" : (String) statusFilter.getSelectedItem();

        List<ID2703125_Order> orders = orderService.getAllOrders();
        int visibleCount = 0;

        for (ID2703125_Order order : orders) {
            String orderId = order.getOrderId();
            ID2703125_Customer customer = order.getCustomer();
            String status = order.getOrderStatus().name();

            if (customerId != null && !customerId.equals(customer.getCustomerId())) continue;
            if (selectedStatus != null && !"All Statuses".equals(selectedStatus)
                    && !selectedStatus.equals(status)) continue;

            String searchable = (orderId + " " + customer.getFullName()).toLowerCase();
            if (!keyword.isEmpty() && !searchable.contains(keyword)) continue;

            tableModel.addRow(new Object[]{
                    orderId,
                    customer.getFullName(),
                    customer.getContactNumber(),
                    order.getDeliveryDate(),
                    order.getDeliveryTimeSlot(),
                    order.calculateProductTotal(),
                    status
            });
            visibleCount++;
        }

        countLabel.setText("Showing " + visibleCount + " of " + orders.size() + " Orders");
    }

    private void showSelectedOrderDetails() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order first.",
                    "Order History", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String orderId = String.valueOf(tableModel.getValueAt(row, 0));
        try {
            ID2703125_Order order = orderService.getOrderById(orderId);
            StringBuilder details = new StringBuilder();
            details.append("Order ID: ").append(order.getOrderId()).append('\n');
            details.append("Customer: ").append(order.getCustomer().getFullName()).append('\n');
            details.append("NIC: ").append(order.getCustomer().getNic()).append('\n');
            details.append("Contact: ").append(order.getCustomer().getContactNumber()).append('\n');
            details.append("Address: ").append(order.getCustomer().getDeliveryAddress()).append('\n');
            details.append("Delivery Date: ").append(order.getDeliveryDate()).append('\n');
            details.append("Time Slot: ").append(order.getDeliveryTimeSlot()).append('\n');
            details.append("Status: ").append(order.getOrderStatus()).append("\n\n");
            details.append("ORDER ITEMS\n");

            for (ID2703125_OrderItem item : order.getOrderItems()) {
                details.append(item.getProduct().getProductName())
                        .append(" | Qty: ").append(item.getQuantity())
                        .append(" | Unit: LKR ").append(item.getUnitPrice())
                        .append(" | Subtotal: LKR ").append(item.calculateSubtotal())
                        .append('\n');
            }
            details.append("\nProduct Total: LKR ").append(order.calculateProductTotal());

            JTextArea textArea = new JTextArea(details.toString(), 18, 55);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                    "Order Details - " + orderId, JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Order History", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshPanel() {
        refreshCustomers();
        refreshOrders();
    }

    private static class CustomerFilter {
        private final String customerId;
        private final String displayName;

        private CustomerFilter(String customerId, String displayName) {
            this.customerId = customerId;
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }
}
