package com.freshmart.app;

import com.freshmart.model.ID2703125_Inventory;
import com.freshmart.repository.ID2703125_CustomerRepository;
import com.freshmart.repository.ID2703125_InvoiceRepository;
import com.freshmart.repository.ID2703125_OrderRepository;
import com.freshmart.service.ID2703125_CustomerService;
import com.freshmart.service.ID2703125_InvoiceService;
import com.freshmart.service.ID2703125_OrderService;
import com.freshmart.service.ID2703125_ProductService;
import com.freshmart.ui.ID2703125_MainFrame;

import javax.swing.*;

public class ID2703125_FreshMartApplication {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getCrossPlatformLookAndFeelClassName()
                );

                ID2703125_Inventory inventory =
                        new ID2703125_Inventory();

                ID2703125_ProductService productService =
                        new ID2703125_ProductService(inventory);

                ID2703125_CustomerRepository customerRepository =
                        new ID2703125_CustomerRepository();

                ID2703125_CustomerService customerService =
                        new ID2703125_CustomerService(customerRepository);

                ID2703125_OrderRepository orderRepository =
                        new ID2703125_OrderRepository();

                ID2703125_OrderService orderService =
                        new ID2703125_OrderService(
                                orderRepository, inventory
                        );

                ID2703125_InvoiceRepository invoiceRepository =
                        new ID2703125_InvoiceRepository();

                ID2703125_InvoiceService invoiceService =
                        new ID2703125_InvoiceService(
                                invoiceRepository, orderService
                        );

                ID2703125_MainFrame mainFrame =
                        new ID2703125_MainFrame(
                                productService,
                                customerService,
                                orderService,
                                invoiceService
                        );

                mainFrame.setVisible(true);

            } catch (Exception exception) {
                exception.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        exception.getMessage(),
                        "Application Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
