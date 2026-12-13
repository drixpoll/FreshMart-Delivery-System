package com.freshmart.ui;

import com.freshmart.model.ID2703125_Product;
import com.freshmart.service.ID2703125_ProductService;
import com.freshmart.service.ID2703125_CustomerService;
import com.freshmart.service.ID2703125_OrderService;
import com.freshmart.service.ID2703125_InvoiceService;

import javax.swing.*;
import java.awt.*;

public class ID2703125_MainFrame extends JFrame {

    private static final Color PRIMARY_COLOR = new Color(18, 51, 62);
    private static final Color SIDEBAR_BUTTON_COLOR = new Color(31, 75, 88);
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 248);
    private static final Color BORDER_COLOR = new Color(220, 225, 228);

    private final ID2703125_ProductService productService;
    private final ID2703125_CustomerService customerService;
    private final ID2703125_OrderService orderService;
    private final ID2703125_InvoiceService invoiceService;

    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    private ID2703125_InventoryPanel inventoryPanel;
    private ID2703125_CustomerPanel customerPanel;
    private ID2703125_OrderPanel orderPanel;
    private ID2703125_OrderHistoryPanel orderHistoryPanel;
    private ID2703125_InvoicePanel invoicePanel;

    private JLabel dashboardProductCountLabel;
    private JLabel dashboardInStockLabel;
    private JLabel dashboardLowStockLabel;
    private JLabel dashboardOutOfStockLabel;

    public ID2703125_MainFrame(
            ID2703125_ProductService productService,
            ID2703125_CustomerService customerService,
            ID2703125_OrderService orderService,
            ID2703125_InvoiceService invoiceService) {

        if (productService == null || customerService == null
                || orderService == null || invoiceService == null) {
            throw new IllegalArgumentException(
                    "All application services are required."
            );
        }

        this.productService = productService;
        this.customerService = customerService;
        this.orderService = orderService;
        this.invoiceService = invoiceService;

        setTitle("FreshMart - Grocery Delivery System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        createHeader();
        createSidebar();
        createMainContent();
    }

    private void createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setPreferredSize(new Dimension(1200, 70));
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("FreshMart");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitle = new JLabel("Grocery Delivery Management");
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void createSidebar() {
        JPanel sidebar = new JPanel(new GridLayout(7, 1, 5, 10));
        sidebar.setBackground(PRIMARY_COLOR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        String[] menuItems = {
                "Dashboard", "Products", "Inventory", "Customers",
                "Orders", "Order History", "Invoices"
        };

        for (String item : menuItems) {
            JButton button = new JButton(item);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setForeground(Color.WHITE);
            button.setBackground(SIDEBAR_BUTTON_COLOR);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.addActionListener(event -> showScreen(item));
            sidebar.add(button);
        }

        add(sidebar, BorderLayout.WEST);
    }

    private void createMainContent() {
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(BACKGROUND_COLOR);

        mainContentPanel.add(createDashboardPanel(), "Dashboard");
        mainContentPanel.add(
                new ID2703125_ProductPanel(productService), "Products");

        inventoryPanel = new ID2703125_InventoryPanel(productService);
        mainContentPanel.add(inventoryPanel, "Inventory");

        customerPanel = new ID2703125_CustomerPanel(customerService);
        mainContentPanel.add(customerPanel, "Customers");

        orderPanel = new ID2703125_OrderPanel(
                customerService, productService, orderService);
        mainContentPanel.add(orderPanel, "Orders");

        orderHistoryPanel = new ID2703125_OrderHistoryPanel(
                orderService, customerService);
        mainContentPanel.add(orderHistoryPanel, "Order History");

        invoicePanel = new ID2703125_InvoicePanel(invoiceService);
        mainContentPanel.add(invoicePanel, "Invoices");

        add(mainContentPanel, BorderLayout.CENTER);
        cardLayout.show(mainContentPanel, "Dashboard");
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 25));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(PRIMARY_COLOR);

        JLabel subtitle = new JLabel(
                "Overview of your grocery delivery system");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setOpaque(false);
        headingPanel.add(heading);
        headingPanel.add(subtitle);
        panel.add(headingPanel, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setOpaque(false);

        dashboardProductCountLabel = new JLabel("0");
        dashboardInStockLabel = new JLabel("0");
        dashboardLowStockLabel = new JLabel("0");
        dashboardOutOfStockLabel = new JLabel("0");

        cardsPanel.add(createDashboardCard(
                "Total Products", dashboardProductCountLabel,
                "All registered products"));
        cardsPanel.add(createDashboardCard(
                "In Stock", dashboardInStockLabel,
                "Products available"));
        cardsPanel.add(createDashboardCard(
                "Low Stock", dashboardLowStockLabel,
                "Products needing attention"));
        cardsPanel.add(createDashboardCard(
                "Out of Stock", dashboardOutOfStockLabel,
                "Unavailable products"));

        refreshDashboardSummary();
        panel.add(cardsPanel, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDashboardSummary() {
        java.util.List<ID2703125_Product> products =
                productService.getAllProducts();

        int inStock = 0;
        int lowStock = 0;
        int outOfStock = 0;

        for (ID2703125_Product product : products) {
            switch (product.getStockStatus()) {
                case IN_STOCK -> inStock++;
                case LOW_STOCK -> lowStock++;
                case OUT_OF_STOCK -> outOfStock++;
            }
        }

        dashboardProductCountLabel.setText(String.valueOf(products.size()));
        dashboardInStockLabel.setText(String.valueOf(inStock));
        dashboardLowStockLabel.setText(String.valueOf(lowStock));
        dashboardOutOfStockLabel.setText(String.valueOf(outOfStock));
    }

    private JPanel createDashboardCard(
            String title, JLabel valueLabel, String description) {

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY_COLOR);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(PRIMARY_COLOR);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        descriptionLabel.setForeground(Color.GRAY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(descriptionLabel, BorderLayout.SOUTH);
        return card;
    }

    private void showScreen(String screenName) {
        if ("Inventory".equals(screenName) && inventoryPanel != null) {
            inventoryPanel.refreshInventory();
        }
        if ("Orders".equals(screenName) && orderPanel != null) {
            orderPanel.refreshPanel();
        }
        if ("Order History".equals(screenName) && orderHistoryPanel != null) {
            orderHistoryPanel.refreshPanel();
        }
        if ("Invoices".equals(screenName) && invoicePanel != null) {
            invoicePanel.refreshPanel();
        }
        if ("Dashboard".equals(screenName)
                && dashboardProductCountLabel != null) {
            refreshDashboardSummary();
        }

        cardLayout.show(mainContentPanel, screenName);
    }
}
