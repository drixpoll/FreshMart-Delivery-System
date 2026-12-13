package com.freshmart.ui;

import com.freshmart.model.ID2703125_Customer;
import com.freshmart.service.ID2703125_CustomerService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class ID2703125_CustomerPanel extends JPanel {

    private static final Color PRIMARY = new Color(18, 51, 62);
    private static final Color BACKGROUND = new Color(245, 247, 248);
    private static final Color BORDER = new Color(220, 225, 228);

    private final ID2703125_CustomerService customerService;

    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JLabel totalCustomersLabel;

    public ID2703125_CustomerPanel(
            ID2703125_CustomerService customerService) {

        if (customerService == null) {
            throw new IllegalArgumentException(
                    "Customer service is required."
            );
        }

        this.customerService = customerService;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);

        topPanel.add(createHeader());
        topPanel.add(Box.createVerticalStrut(15));
        topPanel.add(createSummary());
        topPanel.add(Box.createVerticalStrut(15));
        topPanel.add(createSearchPanel());

        add(topPanel, BorderLayout.NORTH);
        add(createCustomerTable(), BorderLayout.CENTER);
        add(createActionPanel(), BorderLayout.SOUTH);

        refreshCustomers();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(PRIMARY);

        JLabel subtitle = new JLabel(
                "Register, search, update and manage customer accounts"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        panel.add(textPanel, BorderLayout.WEST);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return panel;
    }

    private JPanel createSummary() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel title = new JLabel("Total Customers");
        title.setForeground(PRIMARY);
        title.setFont(new Font("Arial", Font.BOLD, 13));

        totalCustomersLabel = new JLabel("0");
        totalCustomersLabel.setForeground(PRIMARY);
        totalCustomersLabel.setFont(new Font("Arial", Font.BOLD, 24));

        panel.add(title, BorderLayout.WEST);
        panel.add(totalCustomersLabel, BorderLayout.EAST);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 8, 4, 8)
        ));

        searchField = new JTextField(20);
        styleTextField(searchField);

        JButton searchButton = createButton("Search NIC");
        searchButton.addActionListener(event -> searchCustomer());

        JButton showAllButton = createSecondaryButton("Show All");
        showAllButton.addActionListener(event -> refreshCustomers());

        searchField.addActionListener(event -> searchCustomer());

        panel.add(new JLabel("Search by NIC:"));
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(showAllButton);

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        return panel;
    }

    private JScrollPane createCustomerTable() {
        String[] columns = {
                "Customer ID",
                "NIC",
                "Full Name",
                "Contact Number",
                "Delivery Address",
                "Email Address"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setRowHeight(29);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setAutoCreateRowSorter(true);
        customerTable.setBackground(Color.WHITE);
        customerTable.setForeground(PRIMARY);
        customerTable.setGridColor(BORDER);
        customerTable.setFont(new Font("Arial", Font.PLAIN, 12));
        customerTable.setSelectionBackground(new Color(210, 230, 235));
        customerTable.setSelectionForeground(PRIMARY);

        customerTable.getTableHeader().setBackground(PRIMARY);
        customerTable.getTableHeader().setForeground(Color.WHITE);
        customerTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER),
                "Registered Customers"
        ));
        return scrollPane;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        panel.setOpaque(false);

        JButton addButton = createButton("Register Customer");
        addButton.addActionListener(event -> showCustomerForm(null));

        JButton updateButton = createButton("Update Selected");
        updateButton.addActionListener(event -> updateSelectedCustomer());

        JButton deleteButton = createDangerButton("Delete Selected");
        deleteButton.addActionListener(event -> deleteSelectedCustomer());

        JButton refreshButton = createSecondaryButton("Refresh");
        refreshButton.addActionListener(event -> refreshCustomers());

        panel.add(refreshButton);
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        return panel;
    }

    public void refreshCustomers() {
        List<ID2703125_Customer> customers =
                customerService.getAllCustomers();

        tableModel.setRowCount(0);

        for (ID2703125_Customer customer : customers) {
            addCustomerRow(customer);
        }

        totalCustomersLabel.setText(
                String.valueOf(customerService.getCustomerCount())
        );
    }

    private void addCustomerRow(ID2703125_Customer customer) {
        tableModel.addRow(new Object[]{
                customer.getCustomerId(),
                customer.getNic(),
                customer.getFullName(),
                customer.getContactNumber(),
                customer.getDeliveryAddress(),
                customer.getEmailAddress()
        });
    }

    private void searchCustomer() {
        String nic = searchField.getText().trim();

        if (nic.isEmpty()) {
            refreshCustomers();
            return;
        }

        tableModel.setRowCount(0);

        try {
            ID2703125_Customer customer =
                    customerService.getCustomerByNic(nic);
            addCustomerRow(customer);
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "No customer found for NIC: " + nic,
                    "Search Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void showCustomerForm(ID2703125_Customer existingCustomer) {
        boolean isUpdate = existingCustomer != null;

        JTextField customerIdField = new JTextField(
                isUpdate ? existingCustomer.getCustomerId() : generateCustomerId()
        );
        JTextField nicField = new JTextField(
                isUpdate ? existingCustomer.getNic() : ""
        );
        JTextField fullNameField = new JTextField(
                isUpdate ? existingCustomer.getFullName() : ""
        );
        JTextField contactField = new JTextField(
                isUpdate ? existingCustomer.getContactNumber() : ""
        );
        JTextField addressField = new JTextField(
                isUpdate ? existingCustomer.getDeliveryAddress() : ""
        );
        JTextField emailField = new JTextField(
                isUpdate ? existingCustomer.getEmailAddress() : ""
        );

        styleTextField(customerIdField);
        styleTextField(nicField);
        styleTextField(fullNameField);
        styleTextField(contactField);
        styleTextField(addressField);
        styleTextField(emailField);

        customerIdField.setEditable(false);
        if (isUpdate) {
            nicField.setEditable(false);
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));

        form.add(new JLabel("Customer ID:"));
        form.add(customerIdField);
        form.add(new JLabel("NIC:"));
        form.add(nicField);
        form.add(new JLabel("Full Name:"));
        form.add(fullNameField);
        form.add(new JLabel("Contact Number:"));
        form.add(contactField);
        form.add(new JLabel("Delivery Address:"));
        form.add(addressField);
        form.add(new JLabel("Email Address:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                isUpdate ? "Update Customer" : "Register Customer",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (isUpdate) {
                customerService.updateCustomer(
                        existingCustomer.getCustomerId(),
                        fullNameField.getText(),
                        contactField.getText(),
                        addressField.getText(),
                        emailField.getText()
                );
            } else {
                ID2703125_Customer customer = new ID2703125_Customer(
                        customerIdField.getText(),
                        nicField.getText(),
                        fullNameField.getText(),
                        contactField.getText(),
                        addressField.getText(),
                        emailField.getText()
                );

                customerService.registerCustomer(customer);
            }

            refreshCustomers();

            JOptionPane.showMessageDialog(
                    this,
                    isUpdate
                            ? "Customer updated successfully."
                            : "Customer registered successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Customer Validation",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateSelectedCustomer() {
        int selectedViewRow = customerTable.getSelectedRow();

        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a customer first."
            );
            return;
        }

        int modelRow = customerTable.convertRowIndexToModel(selectedViewRow);
        String customerId = tableModel.getValueAt(modelRow, 0).toString();

        try {
            ID2703125_Customer customer =
                    customerService.getCustomerById(customerId);
            showCustomerForm(customer);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteSelectedCustomer() {
        int selectedViewRow = customerTable.getSelectedRow();

        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a customer first."
            );
            return;
        }

        int modelRow = customerTable.convertRowIndexToModel(selectedViewRow);
        String customerId = tableModel.getValueAt(modelRow, 0).toString();
        String customerName = tableModel.getValueAt(modelRow, 2).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete customer " + customerName + " (" + customerId + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            customerService.deleteCustomer(customerId);
            refreshCustomers();

            JOptionPane.showMessageDialog(
                    this,
                    "Customer deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private String generateCustomerId() {
        String id;
        do {
            id = "CUS-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();
        } while (customerIdExists(id));

        return id;
    }

    private boolean customerIdExists(String customerId) {
        try {
            customerService.getCustomerById(customerId);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Customer Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void styleTextField(JTextField field) {
        field.setBackground(Color.WHITE);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 7, 7, 7)
        ));
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(230, 235, 238));
        button.setForeground(PRIMARY);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        return button;
    }

    private JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(170, 55, 55));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        return button;
    }
}
