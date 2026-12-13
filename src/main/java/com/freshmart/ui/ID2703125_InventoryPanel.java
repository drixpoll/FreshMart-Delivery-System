
package com.freshmart.ui;

import com.freshmart.model.ID2703125_Product;
import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.service.ID2703125_ProductService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ID2703125_InventoryPanel extends JPanel {

    private static final Color PRIMARY =
            new Color(18, 51, 62);

    private static final Color BACKGROUND =
            new Color(245, 247, 248);

    private static final Color BORDER =
            new Color(220, 225, 228);

    private final ID2703125_ProductService productService;

    private JTable inventoryTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> categoryFilter;
    private JComboBox<String> statusFilter;

    private JTextField searchField;

    private JLabel totalLabel;
    private JLabel inStockLabel;
    private JLabel lowStockLabel;
    private JLabel outOfStockLabel;

    public ID2703125_InventoryPanel(
            ID2703125_ProductService productService) {

        if (productService == null) {
            throw new IllegalArgumentException(
                    "Product service is required."
            );
        }

        this.productService = productService;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(
                new EmptyBorder(25, 25, 25, 25)
        );

        // Create all UI components
        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        topPanel.setOpaque(false);

        topPanel.add(createHeader());
        topPanel.add(Box.createVerticalStrut(18));

        topPanel.add(createSummary());
        topPanel.add(Box.createVerticalStrut(18));

        topPanel.add(createFilters());

        add(topPanel, BorderLayout.NORTH);

        add(createInventoryTable(), BorderLayout.CENTER);

        add(createActions(), BorderLayout.SOUTH);

        refreshInventory();
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new BorderLayout()
        );

        panel.setOpaque(false);

        JLabel title = new JLabel(
                "Inventory Management"
        );

        title.setFont(
                new Font("Arial", Font.BOLD, 26)
        );

        title.setForeground(PRIMARY);

        JLabel subtitle = new JLabel(
                "Monitor product quantities and stock availability"
        );

        subtitle.setForeground(Color.GRAY);

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        JPanel textPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        textPanel.setOpaque(false);

        textPanel.add(title);
        textPanel.add(subtitle);

        panel.add(textPanel, BorderLayout.WEST);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 65)
        );

        return panel;
    }

    // ================= SUMMARY =================

    private JPanel createSummary() {

        JPanel summaryPanel = new JPanel(
                new GridLayout(1, 4, 12, 12)
        );

        summaryPanel.setOpaque(false);

        totalLabel = new JLabel("0");
        inStockLabel = new JLabel("0");
        lowStockLabel = new JLabel("0");
        outOfStockLabel = new JLabel("0");

        summaryPanel.add(
                createSummaryCard(
                        "Total Products",
                        totalLabel,
                        PRIMARY
                )
        );

        summaryPanel.add(
                createSummaryCard(
                        "In Stock",
                        inStockLabel,
                        new Color(30, 130, 75)
                )
        );

        summaryPanel.add(
                createSummaryCard(
                        "Low Stock",
                        lowStockLabel,
                        new Color(190, 125, 25)
                )
        );

        summaryPanel.add(
                createSummaryCard(
                        "Out of Stock",
                        outOfStockLabel,
                        new Color(180, 55, 55)
                )
        );

        summaryPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 105)
        );

        return summaryPanel;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel,
            Color valueColor) {

        JPanel card = new JPanel(
                new GridLayout(2, 1, 5, 8)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setForeground(PRIMARY);

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        valueLabel.setForeground(valueColor);

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 25)
        );

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }

    // ================= FILTERS =================

    private JPanel createFilters() {

        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        filterPanel.setBackground(Color.WHITE);

        filterPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(5, 8, 5, 8)
                )
        );

        searchField = new JTextField(13);

        styleTextField(searchField);

        categoryFilter = new JComboBox<>();

        categoryFilter.addItem("ALL CATEGORIES");

        for (ID2703125_ProductCategory category :
                ID2703125_ProductCategory.values()) {

            categoryFilter.addItem(category.name());
        }

        statusFilter = new JComboBox<>();

        statusFilter.addItem("ALL STATUSES");

        for (ID2703125_StockStatus status :
                ID2703125_StockStatus.values()) {

            statusFilter.addItem(status.name());
        }

        styleComboBox(categoryFilter);
        styleComboBox(statusFilter);

        JButton searchButton = createButton("Search");

        searchButton.addActionListener(
                event -> applyFilters()
        );

        JButton filterButton = createButton("Apply Filters");

        filterButton.addActionListener(
                event -> applyFilters()
        );

        JButton resetButton = createSecondaryButton("Reset");

        resetButton.addActionListener(event -> {

            searchField.setText("");

            categoryFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);

            refreshInventory();
        });

        searchField.addActionListener(
                event -> applyFilters()
        );

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilter);

        filterPanel.add(new JLabel("Stock Status:"));
        filterPanel.add(statusFilter);

        filterPanel.add(searchButton);
        filterPanel.add(filterButton);
        filterPanel.add(resetButton);

        filterPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 65)
        );

        return filterPanel;
    }

    // ================= TABLE =================

    private JScrollPane createInventoryTable() {

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price (LKR)",
                "Stock Quantity",
                "Stock Status"
        };

        tableModel = new DefaultTableModel(
                columns, 0
        ) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };

        inventoryTable = new JTable(tableModel);

        inventoryTable.setRowHeight(30);

        inventoryTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        inventoryTable.setBackground(Color.WHITE);
        inventoryTable.setForeground(PRIMARY);

        inventoryTable.setGridColor(BORDER);

        inventoryTable.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        inventoryTable.setSelectionBackground(
                new Color(210, 230, 235)
        );

        inventoryTable.setSelectionForeground(
                PRIMARY
        );

        inventoryTable.getTableHeader().setBackground(PRIMARY);

        inventoryTable.getTableHeader().setForeground(Color.WHITE);

        inventoryTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        inventoryTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(
                inventoryTable
        );

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER),
                        "Inventory Products"
                )
        );

        return scrollPane;
    }

    // ================= ACTIONS =================

    private JPanel createActions() {

        JButton refreshButton =
                createSecondaryButton("Refresh Inventory");

        refreshButton.addActionListener(
                event -> refreshInventory()
        );

        JButton updateStockButton =
                createButton("Update Selected Stock");

        updateStockButton.addActionListener(
                event -> updateSelectedStock()
        );

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        actionPanel.setOpaque(false);

        actionPanel.add(refreshButton);
        actionPanel.add(updateStockButton);

        return actionPanel;
    }

    // ================= REFRESH =================

    public void refreshInventory() {

        List<ID2703125_Product> products =
                productService.getAllProducts();

        updateSummary(products);

        displayProducts(products);
    }

    // ================= SUMMARY UPDATE =================

    private void updateSummary(
            List<ID2703125_Product> products) {

        int total = products.size();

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

        totalLabel.setText(String.valueOf(total));
        inStockLabel.setText(String.valueOf(inStock));
        lowStockLabel.setText(String.valueOf(lowStock));
        outOfStockLabel.setText(String.valueOf(outOfStock));
    }

    // ================= DISPLAY PRODUCTS =================

    private void displayProducts(
            List<ID2703125_Product> products) {

        tableModel.setRowCount(0);

        for (ID2703125_Product product : products) {

            tableModel.addRow(new Object[]{

                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getUnitPrice(),
                    product.getStockQuantity(),
                    product.getStockStatus()
            });
        }
    }

    // ================= FILTER PRODUCTS =================

    private void applyFilters() {

        String keyword = searchField.getText().trim();

        String selectedCategory =
                (String) categoryFilter.getSelectedItem();

        String selectedStatus =
                (String) statusFilter.getSelectedItem();

        List<ID2703125_Product> products;

        if (keyword.isEmpty()) {

            products = productService.getAllProducts();

        } else {

            products = productService.searchProducts(keyword);
        }

        tableModel.setRowCount(0);

        for (ID2703125_Product product : products) {

            boolean categoryMatches =
                    "ALL CATEGORIES".equals(selectedCategory)
                            || product.getCategory().name()
                            .equals(selectedCategory);

            boolean statusMatches =
                    "ALL STATUSES".equals(selectedStatus)
                            || product.getStockStatus().name()
                            .equals(selectedStatus);

            if (categoryMatches && statusMatches) {

                tableModel.addRow(new Object[]{

                        product.getProductId(),
                        product.getProductName(),
                        product.getCategory(),
                        product.getUnitPrice(),
                        product.getStockQuantity(),
                        product.getStockStatus()
                });
            }
        }
    }

    // ================= UPDATE STOCK =================

    private void updateSelectedStock() {

        int selectedViewRow =
                inventoryTable.getSelectedRow();

        if (selectedViewRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first."
            );

            return;
        }

        // Convert sorted table row to model row
        int selectedRow =
                inventoryTable.convertRowIndexToModel(
                        selectedViewRow
                );

        String productId = tableModel.getValueAt(
                selectedRow, 0
        ).toString();

        try {

            ID2703125_Product product =
                    productService.getProductById(productId);

            JTextField quantityField = new JTextField(
                    String.valueOf(product.getStockQuantity())
            );

            styleTextField(quantityField);

            JComboBox<ID2703125_StockStatus> statusBox =
                    new JComboBox<>(
                            ID2703125_StockStatus.values()
                    );

            statusBox.setSelectedItem(
                    product.getStockStatus()
            );

            styleComboBox(statusBox);

            JPanel form = new JPanel(
                    new GridLayout(2, 2, 10, 12)
            );

            form.add(new JLabel("Stock Quantity:"));
            form.add(quantityField);

            form.add(new JLabel("Stock Status:"));
            form.add(statusBox);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Update Stock - " + productId,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            if (quantity < 0) {

                throw new IllegalArgumentException(
                        "Stock quantity cannot be negative."
                );
            }

            ID2703125_StockStatus status =
                    (ID2703125_StockStatus)
                            statusBox.getSelectedItem();

            if (status == null) {

                throw new IllegalArgumentException(
                        "Please select a stock status."
                );
            }

            if (quantity == 0
                    && status != ID2703125_StockStatus.OUT_OF_STOCK) {

                throw new IllegalArgumentException(
                        "Zero quantity must have OUT_OF_STOCK status."
                );
            }

            if (quantity > 0
                    && status == ID2703125_StockStatus.OUT_OF_STOCK) {

                throw new IllegalArgumentException(
                        "Products with available quantity cannot be OUT_OF_STOCK."
                );
            }

            productService.updateStockQuantity(
                    productId,
                    quantity
            );

            productService.updateStockStatus(
                    productId,
                    status
            );

            refreshInventory();

            JOptionPane.showMessageDialog(
                    this,
                    "Stock updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid whole number for stock quantity.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception exception) {

            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Stock Update Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= STYLING =================

    private void styleTextField(JTextField field) {

        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);

        field.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(7, 7, 7, 7)
                )
        );
    }

    private void styleComboBox(JComboBox<?> combo) {

        combo.setBackground(Color.WHITE);
        combo.setForeground(PRIMARY);

        combo.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(
                new Color(230, 235, 238)
        );

        button.setForeground(PRIMARY);

        button.setFocusPainted(false);

        button.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        return button;
    }
}
