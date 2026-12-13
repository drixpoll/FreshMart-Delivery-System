package com.freshmart.ui;

import com.freshmart.model.ID2703125_Invoice;
import com.freshmart.model.ID2703125_Order;
import com.freshmart.service.ID2703125_InvoiceService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class ID2703125_InvoicePanel extends JPanel {

    private static final Color PRIMARY = new Color(18, 51, 62);
    private static final Color BACKGROUND = new Color(245, 247, 248);
    private static final Color BORDER = new Color(220, 225, 228);

    private final ID2703125_InvoiceService invoiceService;

    private JComboBox<ID2703125_Order> orderComboBox;
    private DefaultTableModel tableModel;
    private JTable invoiceTable;
    private JTextArea previewArea;
    private JLabel countLabel;

    private List<ID2703125_Invoice> displayedInvoices = List.of();
    private ID2703125_Invoice selectedInvoice;

    public ID2703125_InvoicePanel(
            ID2703125_InvoiceService invoiceService) {

        if (invoiceService == null) {
            throw new IllegalArgumentException(
                    "Invoice service is required."
            );
        }

        this.invoiceService = invoiceService;

        setLayout(new BorderLayout(12, 12));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createHistoryPanel(), BorderLayout.CENTER);
        add(createPreviewPanel(), BorderLayout.SOUTH);

        refreshPanel();
    }

    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JLabel title = new JLabel("Invoice Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(PRIMARY);

        JLabel subtitle = new JLabel(
                "Generate, view and save customer invoices"
        );
        subtitle.setForeground(Color.GRAY);

        JPanel labels = new JPanel(new GridLayout(2, 1, 3, 3));
        labels.setOpaque(false);
        labels.add(title);
        labels.add(subtitle);

        countLabel = new JLabel("Invoices: 0");
        countLabel.setForeground(PRIMARY);
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));

        heading.add(labels, BorderLayout.WEST);
        heading.add(countLabel, BorderLayout.EAST);

        JPanel generation = createCard();
        generation.setLayout(new BorderLayout(10, 8));

        JLabel generationTitle = new JLabel("Generate New Invoice");
        generationTitle.setFont(new Font("Arial", Font.BOLD, 16));
        generationTitle.setForeground(PRIMARY);

        orderComboBox = new JComboBox<>();
        orderComboBox.setFont(new Font("Arial", Font.PLAIN, 13));
        orderComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof ID2703125_Order order) {
                    setText(
                            "Order ID: " + order.getOrderId()
                                    + " | Customer: "
                                    + order.getCustomer().getFullName()
                    );
                } else {
                    setText("Select an order");
                }

                return this;
            }
        });

        JButton refreshButton = createButton("Refresh Orders");
        refreshButton.addActionListener(event -> refreshPanel());

        JButton generateButton = createButton("Generate Invoice");
        generateButton.addActionListener(event -> generateInvoice());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        actions.setOpaque(false);
        actions.add(refreshButton);
        actions.add(generateButton);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(orderComboBox, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);

        generation.add(generationTitle, BorderLayout.NORTH);
        generation.add(row, BorderLayout.CENTER);

        top.add(heading, BorderLayout.NORTH);
        top.add(generation, BorderLayout.SOUTH);

        return top;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Invoice History");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(PRIMARY);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Invoice ID",
                        "Order ID",
                        "Invoice Date",
                        "Final Payable (LKR)"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        invoiceTable = new JTable(tableModel);
        invoiceTable.setRowHeight(26);
        invoiceTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        invoiceTable.setAutoCreateRowSorter(true);
        invoiceTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        invoiceTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedInvoice();
            }
        });

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(invoiceTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPreviewPanel() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Invoice Preview");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(PRIMARY);

        previewArea = new JTextArea(9, 70);
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        previewArea.setText(
                "Select an invoice from the history table or generate a new invoice."
        );
        previewArea.setMargin(new Insets(10, 10, 10, 10));

        JButton saveButton = createButton("Save Invoice as TXT");
        saveButton.addActionListener(event -> saveInvoice());

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        actions.setOpaque(false);
        actions.add(saveButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(previewArea), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(700, 250));

        return panel;
    }

    private void generateInvoice() {
        ID2703125_Order order =
                (ID2703125_Order) orderComboBox.getSelectedItem();

        if (order == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an order.",
                    "Order Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            selectedInvoice = invoiceService.generateInvoice(
                    order.getOrderId()
            );

            previewArea.setText(selectedInvoice.generateInvoice());
            previewArea.setCaretPosition(0);

            refreshPanel();
            selectInvoiceInTable(selectedInvoice.getInvoiceId());

            JOptionPane.showMessageDialog(
                    this,
                    "Invoice generated successfully: "
                            + selectedInvoice.getInvoiceId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Invoice Generation Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void refreshPanel() {
        refreshOrderComboBox();
        refreshInvoiceTable();
        countLabel.setText(
                "Invoices: " + invoiceService.getInvoiceCount()
        );
    }

    private void refreshOrderComboBox() {
        String previousOrderId = null;
        Object previous = orderComboBox.getSelectedItem();

        if (previous instanceof ID2703125_Order order) {
            previousOrderId = order.getOrderId();
        }

        orderComboBox.removeAllItems();

        for (ID2703125_Order order : invoiceService.getAllOrders()) {
            if (invoiceService.getInvoiceByOrderId(order.getOrderId()) == null) {
                orderComboBox.addItem(order);
            }
        }

        if (previousOrderId != null) {
            for (int i = 0; i < orderComboBox.getItemCount(); i++) {
                if (orderComboBox.getItemAt(i)
                        .getOrderId().equals(previousOrderId)) {
                    orderComboBox.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void refreshInvoiceTable() {
        tableModel.setRowCount(0);
        displayedInvoices = invoiceService.getAllInvoices();

        for (ID2703125_Invoice invoice : displayedInvoices) {
            tableModel.addRow(new Object[]{
                    invoice.getInvoiceId(),
                    invoice.getOrder().getOrderId(),
                    invoice.getInvoiceDate(),
                    invoice.getFinalPayableAmount().toPlainString()
            });
        }
    }

    private void showSelectedInvoice() {
        int viewRow = invoiceTable.getSelectedRow();
        if (viewRow < 0) {
            return;
        }

        int modelRow = invoiceTable.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= displayedInvoices.size()) {
            return;
        }

        selectedInvoice = displayedInvoices.get(modelRow);
        previewArea.setText(selectedInvoice.generateInvoice());
        previewArea.setCaretPosition(0);
    }

    private void selectInvoiceInTable(String invoiceId) {
        for (int i = 0; i < displayedInvoices.size(); i++) {
            if (displayedInvoices.get(i).getInvoiceId().equals(invoiceId)) {
                int viewRow = invoiceTable.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    invoiceTable.setRowSelectionInterval(viewRow, viewRow);
                }
                return;
            }
        }
    }

    private void saveInvoice() {
        if (selectedInvoice == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select or generate an invoice first.",
                    "No Invoice Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Invoice");
        chooser.setSelectedFile(
                new File(selectedInvoice.getInvoiceId() + ".txt")
        );

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "File already exists. Overwrite it?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION
            );
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            Files.writeString(
                    file.toPath(),
                    selectedInvoice.generateInvoice(),
                    StandardCharsets.UTF_8
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Invoice saved:\n" + file.getAbsolutePath(),
                    "Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Save Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(12, 12, 12, 12)
        ));
        return panel;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
