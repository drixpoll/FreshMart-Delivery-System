
package com.freshmart.ui;

import com.freshmart.model.ID2703125_Product;
import com.freshmart.enums.ID2703125_ProductCategory;
import com.freshmart.enums.ID2703125_StockStatus;
import com.freshmart.service.ID2703125_ProductService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class ID2703125_ProductPanel extends JPanel {

    private static final Color PRIMARY_COLOR =
            new Color(18, 51, 62);

    private static final Color BACKGROUND_COLOR =
            new Color(245, 247, 248);

    private static final Color BORDER_COLOR =
            new Color(200, 210, 215);

    private static final Color TEXT_COLOR =
            new Color(18, 51, 62);

    private final ID2703125_ProductService productService;

    private JTextField productIdField;
    private JTextField productNameField;
    private JTextField unitPriceField;
    private JTextField stockQuantityField;
    private JTextField searchField;

    private JComboBox<ID2703125_ProductCategory> categoryCombo;
    private JComboBox<ID2703125_StockStatus> statusCombo;

    private JTable productTable;
    private DefaultTableModel tableModel;

    private JPanel contentPanel;

    public ID2703125_ProductPanel(
            ID2703125_ProductService productService) {

        this.productService = productService;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND_COLOR);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        contentPanel = new JPanel();

        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
        );

        contentPanel.setBackground(BACKGROUND_COLOR);

        createHeading();
        createProductForm();
        createProductTable();

        JScrollPane contentScrollPane =
                new JScrollPane(contentPanel);

        contentScrollPane.setBorder(null);
        contentScrollPane.getViewport().setBackground(
                BACKGROUND_COLOR
        );

        contentScrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        add(contentScrollPane, BorderLayout.CENTER);

        refreshProductTable();
    }

    // ================= HEADING =================

    private void createHeading() {

        JPanel headingPanel = new JPanel(
                new BorderLayout()
        );

        headingPanel.setBackground(BACKGROUND_COLOR);
        headingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(
                "Product Management"
        );

        heading.setFont(
                new Font("Arial", Font.BOLD, 26)
        );

        heading.setForeground(PRIMARY_COLOR);

        JLabel subtitle = new JLabel(
                "Add, search, update and manage grocery products"
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        subtitle.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        textPanel.setOpaque(false);
        textPanel.add(heading);
        textPanel.add(subtitle);

        headingPanel.add(textPanel, BorderLayout.WEST);

        contentPanel.add(headingPanel);
        contentPanel.add(Box.createVerticalStrut(20));
    }

    // ================= PRODUCT FORM =================

    private void createProductForm() {

        JPanel formPanel = new JPanel(
                new GridLayout(3, 4, 15, 15)
        );

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                BorderFactory.createLineBorder(
                                        BORDER_COLOR
                                ),
                                "Add New Product"
                        ),
                        new EmptyBorder(15, 15, 15, 15)
                )
        );

        // Initialize text fields

        productIdField = new JTextField();
        productNameField = new JTextField();
        unitPriceField = new JTextField();
        stockQuantityField = new JTextField();

        // Initialize combo boxes BEFORE styling

        categoryCombo = new JComboBox<>(
                ID2703125_ProductCategory.values()
        );

        statusCombo = new JComboBox<>(
                ID2703125_StockStatus.values()
        );

        // Style text fields

        styleTextField(productIdField);
        styleTextField(productNameField);
        styleTextField(unitPriceField);
        styleTextField(stockQuantityField);

        // Style combo boxes

        styleComboBox(categoryCombo);
        styleComboBox(statusCombo);

        // Labels and inputs

        addFormField(formPanel, "Product ID", productIdField);
        addFormField(formPanel, "Product Name", productNameField);

        addFormField(formPanel, "Category", categoryCombo);
        addFormField(formPanel, "Unit Price (LKR)", unitPriceField);

        addFormField(formPanel, "Stock Quantity", stockQuantityField);
        addFormField(formPanel, "Stock Status", statusCombo);

        // Buttons

        JButton addButton = createButton(
                "Add Product",
                PRIMARY_COLOR
        );

        addButton.addActionListener(
                event -> addProduct()
        );

        JButton clearButton = createButton(
                "Clear",
                new Color(100, 110, 115)
        );

        clearButton.addActionListener(
                event -> clearForm()
        );

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setOpaque(false);

        buttonPanel.add(clearButton);
        buttonPanel.add(addButton);

        JPanel formContainer = new JPanel(
                new BorderLayout(10, 10)
        );

        formContainer.setOpaque(false);

        formContainer.add(
                formPanel,
                BorderLayout.CENTER
        );

        formContainer.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        formContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(formContainer);
        contentPanel.add(Box.createVerticalStrut(20));
    }

    // ================= FORM FIELD HELPER =================

    private void addFormField(
            JPanel panel,
            String labelText,
            JComponent input) {

        JLabel label = new JLabel(labelText);

        label.setForeground(TEXT_COLOR);

        label.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        panel.add(label);
        panel.add(input);
    }

    // ================= TEXT FIELD STYLE =================

    private void styleTextField(JTextField field) {

        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(TEXT_COLOR);

        field.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(8, 8, 8, 8)
                )
        );

        field.setPreferredSize(
                new Dimension(180, 38)
        );
    }

    // ================= COMBO BOX STYLE =================

    private void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT_COLOR);

        comboBox.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        comboBox.setPreferredSize(
                new Dimension(180, 38)
        );
    }

    // ================= BUTTON STYLE =================

    private JButton createButton(
            String text,
            Color background) {

        JButton button = new JButton(text);

        button.setBackground(background);
        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setMargin(
                new Insets(10, 15, 10, 15)
        );

        return button;
    }

    // ================= PRODUCT TABLE =================

    private void createProductTable() {

        String[] columns = {
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price",
                "Stock Quantity",
                "Stock Status"
        };

        tableModel = new DefaultTableModel(
                columns,
                0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };

        productTable = new JTable(tableModel);

        productTable.setRowHeight(30);

        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        productTable.setBackground(Color.WHITE);
        productTable.setForeground(TEXT_COLOR);

        productTable.setGridColor(BORDER_COLOR);

        productTable.setSelectionBackground(
                new Color(210, 230, 235)
        );

        productTable.setSelectionForeground(TEXT_COLOR);

        productTable.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        productTable.getTableHeader().setBackground(
                PRIMARY_COLOR
        );

        productTable.getTableHeader().setForeground(
                Color.WHITE
        );

        productTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane tableScrollPane =
                new JScrollPane(productTable);

        tableScrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        "Product List"
                )
        );

        tableScrollPane.setPreferredSize(
                new Dimension(900, 320)
        );

        // Search field

        searchField = new JTextField(20);

        styleTextField(searchField);

        JButton searchButton = createButton(
                "Search",
                PRIMARY_COLOR
        );

        searchButton.addActionListener(
                event -> searchProducts()
        );

        JButton showAllButton = createButton(
                "Show All",
                new Color(100, 110, 115)
        );

        showAllButton.addActionListener(event -> {
            searchField.setText("");
            refreshProductTable();
        });

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search Product:");

        searchLabel.setForeground(TEXT_COLOR);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // Action buttons

        JButton refreshButton = createButton(
                "Refresh",
                new Color(100, 110, 115)
        );

        refreshButton.addActionListener(
                event -> refreshProductTable()
        );

        JButton updateButton = createButton(
                "Update Selected Product",
                PRIMARY_COLOR
        );

        updateButton.addActionListener(
                event -> updateSelectedProduct()
        );

        JButton deleteButton = createButton(
                "Delete Selected Product",
                new Color(170, 55, 55)
        );

        deleteButton.addActionListener(
                event -> deleteSelectedProduct()
        );

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        actionPanel.setOpaque(false);

        actionPanel.add(refreshButton);
        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);

        JPanel tableContainer = new JPanel(
                new BorderLayout(10, 10)
        );

        tableContainer.setOpaque(false);

        tableContainer.add(
                searchPanel,
                BorderLayout.NORTH
        );

        tableContainer.add(
                tableScrollPane,
                BorderLayout.CENTER
        );

        tableContainer.add(
                actionPanel,
                BorderLayout.SOUTH
        );

        tableContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(tableContainer);
    }

    // ================= ADD PRODUCT =================

    private void addProduct() {

        try {

            String productId =
                    productIdField.getText().trim();

            String productName =
                    productNameField.getText().trim();

            if (productId.isEmpty() || productName.isEmpty()) {

                throw new IllegalArgumentException(
                        "Product ID and Product Name are required."
                );
            }

            BigDecimal unitPrice = new BigDecimal(
                    unitPriceField.getText().trim()
            );

            int stockQuantity = Integer.parseInt(
                    stockQuantityField.getText().trim()
            );

            ID2703125_ProductCategory category =
                    (ID2703125_ProductCategory)
                            categoryCombo.getSelectedItem();

            ID2703125_StockStatus status =
                    (ID2703125_StockStatus)
                            statusCombo.getSelectedItem();

            ID2703125_Product product =
                    new ID2703125_Product(
                            productId,
                            productName,
                            category,
                            unitPrice,
                            stockQuantity,
                            status
                    );

            productService.addProduct(product);

            JOptionPane.showMessageDialog(
                    this,
                    "Product added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            refreshProductTable();

        } catch (NumberFormatException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid price and stock quantity.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception exception) {

            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Product Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= SEARCH PRODUCTS =================

    private void searchProducts() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            refreshProductTable();
            return;
        }

        tableModel.setRowCount(0);

        for (ID2703125_Product product :
                productService.searchProducts(keyword)) {

            addProductToTable(product);
        }

        if (tableModel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "No products found.",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ================= UPDATE PRODUCT =================

    private void updateSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first."
            );

            return;
        }

        String productId = tableModel.getValueAt(
                selectedRow,
                0
        ).toString();

        try {

            ID2703125_Product product = null;

            for (ID2703125_Product current :
                    productService.getAllProducts()) {

                if (current.getProductId().equals(productId)) {
                    product = current;
                    break;
                }
            }

            if (product == null) {

                throw new IllegalArgumentException(
                        "Product not found."
                );
            }

            JTextField nameField = new JTextField(
                    product.getProductName()
            );

            JTextField priceField = new JTextField(
                    product.getUnitPrice().toString()
            );

            JTextField quantityField = new JTextField(
                    String.valueOf(product.getStockQuantity())
            );

            styleTextField(nameField);
            styleTextField(priceField);
            styleTextField(quantityField);

            JComboBox<ID2703125_ProductCategory> categoryBox =
                    new JComboBox<>(
                            ID2703125_ProductCategory.values()
                    );

            categoryBox.setSelectedItem(
                    product.getCategory()
            );

            styleComboBox(categoryBox);

            JComboBox<ID2703125_StockStatus> statusBox =
                    new JComboBox<>(
                            ID2703125_StockStatus.values()
                    );

            statusBox.setSelectedItem(
                    product.getStockStatus()
            );

            styleComboBox(statusBox);

            JPanel form = new JPanel(
                    new GridLayout(5, 2, 10, 10)
            );

            form.setBackground(Color.WHITE);
            form.setBorder(new EmptyBorder(15, 15, 15, 15));

            addFormField(form, "Product Name:", nameField);
            addFormField(form, "Category:", categoryBox);
            addFormField(form, "Unit Price:", priceField);
            addFormField(form, "Stock Quantity:", quantityField);
            addFormField(form, "Stock Status:", statusBox);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Update Product - " + productId,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String name = nameField.getText().trim();

            if (name.isEmpty()) {
                throw new IllegalArgumentException(
                        "Product name is required."
                );
            }

            BigDecimal price = new BigDecimal(
                    priceField.getText().trim()
            );

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            ID2703125_ProductCategory category =
                    (ID2703125_ProductCategory)
                            categoryBox.getSelectedItem();

            ID2703125_StockStatus status =
                    (ID2703125_StockStatus)
                            statusBox.getSelectedItem();

            product.updateProduct(
                    name,
                    category,
                    price
            );

            product.updateStockQuantity(quantity);

            product.updateStockStatus(status);

            refreshProductTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Product updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid price and stock quantity.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception exception) {

            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= DELETE PRODUCT =================

    private void deleteSelectedProduct() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first."
            );

            return;
        }

        String productId = tableModel.getValueAt(
                selectedRow,
                0
        ).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete product "
                        + productId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {

                productService.removeProduct(productId);

                refreshProductTable();

                JOptionPane.showMessageDialog(
                        this,
                        "Product deleted successfully."
                );

            } catch (Exception exception) {

                JOptionPane.showMessageDialog(
                        this,
                        exception.getMessage(),
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ================= REFRESH TABLE =================

    private void refreshProductTable() {

        tableModel.setRowCount(0);

        for (ID2703125_Product product :
                productService.getAllProducts()) {

            addProductToTable(product);
        }
    }

    private void addProductToTable(
            ID2703125_Product product) {

        tableModel.addRow(new Object[]{

                product.getProductId(),
                product.getProductName(),
                product.getCategory(),
                product.getUnitPrice(),
                product.getStockQuantity(),
                product.getStockStatus()
        });
    }

    // ================= CLEAR FORM =================

    private void clearForm() {

        productIdField.setText("");
        productNameField.setText("");
        unitPriceField.setText("");
        stockQuantityField.setText("");

        categoryCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);

        productIdField.requestFocusInWindow();
    }
}
