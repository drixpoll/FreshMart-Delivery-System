package com.freshmart.ui;

import com.freshmart.builder.ID2703125_OrderBuilder;
import com.freshmart.model.ID2703125_Customer;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.model.ID2703125_OrderItem;
import com.freshmart.model.ID2703125_Product;
import com.freshmart.enums.ID2703125_OrderStatus;
import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.service.ID2703125_CustomerService;
import com.freshmart.service.ID2703125_OrderService;
import com.freshmart.service.ID2703125_ProductService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ID2703125_OrderPanel extends JPanel {

    private static final Color PRIMARY = new Color(18, 51, 62);
    private static final Color BACKGROUND = new Color(245, 247, 248);
    private static final Color BORDER = new Color(220, 225, 228);

    private final ID2703125_CustomerService customerService;
    private final ID2703125_ProductService productService;
    private final ID2703125_OrderService orderService;

    private JComboBox<ID2703125_Customer> customerCombo;
    private JComboBox<ID2703125_Product> productCombo;
    private JSpinner quantitySpinner;
    private JSpinner deliveryDateSpinner;
    private JComboBox<String> timeSlotCombo;

    private DefaultTableModel cartModel;
    private JTable cartTable;
    private final List<ID2703125_OrderItem> cartItems = new ArrayList<>();

    private DefaultTableModel ordersModel;
    private JTable ordersTable;
    private JLabel cartTotalLabel;
    private JLabel orderCountLabel;

    public ID2703125_OrderPanel(
            ID2703125_CustomerService customerService,
            ID2703125_ProductService productService,
            ID2703125_OrderService orderService) {

        if (customerService == null || productService == null || orderService == null) {
            throw new IllegalArgumentException("Customer, product and order services are required.");
        }

        this.customerService = customerService;
        this.productService = productService;
        this.orderService = orderService;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createOrdersPanel(), BorderLayout.SOUTH);

        refreshCustomers();
        refreshProducts();
        refreshOrders();
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Order Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(PRIMARY);

        orderCountLabel = new JLabel("Total Orders: 0");
        orderCountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        orderCountLabel.setForeground(PRIMARY);

        panel.add(title, BorderLayout.WEST);
        panel.add(orderCountLabel, BorderLayout.EAST);
        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        JPanel orderDetails = createCard();
        orderDetails.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        customerCombo = new JComboBox<>();
        customerCombo.setPreferredSize(new Dimension(250, 32));
        addField(orderDetails, gbc, 0, 0, "Customer", customerCombo);

        deliveryDateSpinner = new JSpinner(new SpinnerDateModel(
                Date.from(LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()),
                null, null, java.util.Calendar.DAY_OF_MONTH));
        deliveryDateSpinner.setEditor(new JSpinner.DateEditor(deliveryDateSpinner, "yyyy-MM-dd"));
        addField(orderDetails, gbc, 2, 0, "Delivery Date", deliveryDateSpinner);

        timeSlotCombo = new JComboBox<>(new String[]{
                "09:00 AM - 12:00 PM",
                "12:00 PM - 03:00 PM",
                "03:00 PM - 06:00 PM",
                "06:00 PM - 09:00 PM"
        });
        addField(orderDetails, gbc, 4, 0, "Delivery Time Slot", timeSlotCombo);

        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(250, 32));
        addField(orderDetails, gbc, 0, 1, "Product (In Stock)", productCombo);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        addField(orderDetails, gbc, 2, 1, "Quantity", quantitySpinner);

        JButton addItemButton = createButton("Add Product");
        addItemButton.addActionListener(e -> addProductToCart());
        gbc.gridx = 4;
        gbc.gridy = 1;
        orderDetails.add(addItemButton, gbc);

        cartModel = new DefaultTableModel(
                new Object[]{"Product ID", "Product Name", "Unit Price (LKR)", "Quantity", "Subtotal (LKR)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);

        JPanel cartPanel = createCard();
        cartPanel.setLayout(new BorderLayout(8, 8));
        JLabel cartHeading = new JLabel("Order Items");
        cartHeading.setFont(new Font("Arial", Font.BOLD, 17));
        cartHeading.setForeground(PRIMARY);
        cartPanel.add(cartHeading, BorderLayout.NORTH);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cartFooter.setOpaque(false);

        JButton removeButton = createButton("Remove Selected");
        removeButton.addActionListener(e -> removeSelectedCartItem());

        cartTotalLabel = new JLabel("Product Total: LKR 0.00");
        cartTotalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cartTotalLabel.setForeground(PRIMARY);

        cartFooter.add(removeButton);
        cartFooter.add(cartTotalLabel);
        cartPanel.add(cartFooter, BorderLayout.SOUTH);

        JPanel upper = new JPanel(new BorderLayout());
        upper.setOpaque(false);
        upper.add(orderDetails, BorderLayout.CENTER);

        panel.add(upper, BorderLayout.NORTH);
        panel.add(cartPanel, BorderLayout.CENTER);

        JButton placeOrderButton = createButton("Place Order");
        placeOrderButton.addActionListener(e -> placeOrder());

        JButton clearButton = createButton("Clear Form");
        clearButton.addActionListener(e -> clearCart());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(clearButton);
        actions.add(placeOrderButton);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(100, 205));

        JLabel heading = new JLabel("Existing Orders");
        heading.setFont(new Font("Arial", Font.BOLD, 17));
        heading.setForeground(PRIMARY);

        ordersModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer", "Delivery Date", "Time Slot", "Product Total (LKR)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersModel);
        styleTable(ordersTable);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);

        JButton dispatchButton = createButton("Mark Out for Delivery");
        dispatchButton.addActionListener(e -> changeSelectedOrderStatus(ID2703125_OrderStatus.OUT_FOR_DELIVERY));

        JButton deliveredButton = createButton("Mark Delivered");
        deliveredButton.addActionListener(e -> changeSelectedOrderStatus(ID2703125_OrderStatus.DELIVERED));

        JButton cancelButton = createButton("Cancel Order");
        cancelButton.addActionListener(e -> changeSelectedOrderStatus(ID2703125_OrderStatus.CANCELLED));

        JButton refreshButton = createButton("Refresh");
        refreshButton.addActionListener(e -> refreshOrders());

        footer.add(dispatchButton);
        footer.add(deliveredButton);
        footer.add(cancelButton);
        footer.add(refreshButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int x, int y,
                          String label, JComponent component) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 13));
        fieldLabel.setForeground(PRIMARY);
        panel.add(fieldLabel, gbc);

        gbc.gridx = x + 1;
        gbc.weightx = 1;
        panel.add(component, gbc);
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(12, 12, 12, 12)));
        return card;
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

    private void styleTable(JTable table) {
        table.setRowHeight(27);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(232, 238, 240));
        table.getTableHeader().setForeground(PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
    }

    private void refreshCustomers() {
        customerCombo.removeAllItems();
        for (ID2703125_Customer customer : customerService.getAllCustomers()) {
            customerCombo.addItem(customer);
        }
        customerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ID2703125_Customer customer) {
                    setText(customer.getFullName() + " (" + customer.getCustomerId() + ")");
                }
                return this;
            }
        });
    }

    private void refreshProducts() {
        productCombo.removeAllItems();
        for (ID2703125_Product product : productService.getAllProducts()) {
            if (product.getStockStatus() == ID2703125_StockStatus.IN_STOCK
                    && product.getStockQuantity() > 0) {
                productCombo.addItem(product);
            }
        }
        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ID2703125_Product product) {
                    setText(product.getProductName() + " | " + product.getProductId()
                            + " | LKR " + product.getUnitPrice()
                            + " | Stock: " + product.getStockQuantity());
                }
                return this;
            }
        });
    }

    private void addProductToCart() {
        ID2703125_Product product = (ID2703125_Product) productCombo.getSelectedItem();
        if (product == null) {
            showError("No In Stock product is available. Add products or update stock first.");
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();
        int alreadyAdded = cartItems.stream()
                .filter(item -> item.getProduct().getProductId().equals(product.getProductId()))
                .mapToInt(ID2703125_OrderItem::getQuantity)
                .sum();

        if (alreadyAdded + quantity > product.getStockQuantity()) {
            showError("Insufficient stock. Available quantity: " + product.getStockQuantity());
            return;
        }

        ID2703125_OrderItem existing = cartItems.stream()
                .filter(item -> item.getProduct().getProductId().equals(product.getProductId()))
                .findFirst().orElse(null);

        if (existing != null) {
            existing.updateQuantity(existing.getQuantity() + quantity);
        } else {
            cartItems.add(new ID2703125_OrderItem(
                    "ITEM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                    product, quantity));
        }

        refreshCartTable();
    }

    private void removeSelectedCartItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select an order item to remove.");
            return;
        }
        cartItems.remove(selectedRow);
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (ID2703125_OrderItem item : cartItems) {
            BigDecimal subtotal = item.calculateSubtotal();
            total = total.add(subtotal);
            cartModel.addRow(new Object[]{
                    item.getProduct().getProductId(),
                    item.getProduct().getProductName(),
                    item.getUnitPrice(),
                    item.getQuantity(),
                    subtotal
            });
        }

        cartTotalLabel.setText("Product Total: LKR " + total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private void clearCart() {
        cartItems.clear();
        refreshCartTable();
        quantitySpinner.setValue(1);
    }

    private void placeOrder() {
        ID2703125_Customer customer = (ID2703125_Customer) customerCombo.getSelectedItem();
        if (customer == null) {
            showError("Register a customer before placing an order.");
            return;
        }
        if (cartItems.isEmpty()) {
            showError("Add at least one product to the order.");
            return;
        }

        try {
            Date selectedDate = (Date) deliveryDateSpinner.getValue();
            LocalDate deliveryDate = selectedDate.toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            String orderId = "ORD-" + UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase();

            ID2703125_OrderBuilder builder = new ID2703125_OrderBuilder()
                    .setOrderId(orderId)
                    .setCustomer(customer)
                    .setDeliveryDate(deliveryDate)
                    .setDeliveryTimeSlot((String) timeSlotCombo.getSelectedItem());

            for (ID2703125_OrderItem item : cartItems) {
                builder.addOrderItem(item);
            }

            orderService.placeOrder(builder);

            JOptionPane.showMessageDialog(this,
                    "Order placed successfully!\nOrder ID: " + orderId
                            + "\nProduct Total: LKR " + cartItems.stream()
                            .map(ID2703125_OrderItem::calculateSubtotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add),
                    "Order Created", JOptionPane.INFORMATION_MESSAGE);

            clearCart();
            refreshProducts();
            refreshOrders();

        } catch (Exception ex) {
            showError(ex.getMessage() == null ? "Unable to place order." : ex.getMessage());
        }
    }

    private void refreshOrders() {
        if (ordersModel == null) {
            return;
        }
        ordersModel.setRowCount(0);
        for (ID2703125_Order order : orderService.getAllOrders()) {
            ordersModel.addRow(new Object[]{
                    order.getOrderId(),
                    order.getCustomer().getFullName(),
                    order.getDeliveryDate(),
                    order.getDeliveryTimeSlot(),
                    order.calculateProductTotal(),
                    order.getOrderStatus()
            });
        }
        orderCountLabel.setText("Total Orders: " + orderService.getOrderCount());
    }

    private void changeSelectedOrderStatus(ID2703125_OrderStatus status) {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select an order first.");
            return;
        }

        String orderId = String.valueOf(ordersModel.getValueAt(selectedRow, 0));
        try {
            if (status == ID2703125_OrderStatus.CANCELLED) {
                int answer = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to cancel " + orderId + "?",
                        "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                if (answer != JOptionPane.YES_OPTION) {
                    return;
                }
                orderService.cancelOrder(orderId);
            } else {
                orderService.updateOrderStatus(orderId, status);
            }
            refreshOrders();
            refreshProducts();
            JOptionPane.showMessageDialog(this, "Order status updated successfully.");
        } catch (Exception ex) {
            showError(ex.getMessage() == null ? "Unable to update order status." : ex.getMessage());
        }
    }

    public void refreshPanel() {
        refreshCustomers();
        refreshProducts();
        refreshOrders();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Order Management",
                JOptionPane.ERROR_MESSAGE);
    }
}
