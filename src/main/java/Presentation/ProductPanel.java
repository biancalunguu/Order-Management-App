package Presentation;

import BusinessLogic.ProductBLL;
import Model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Product panel
 */

public class ProductPanel extends JPanel {
    private final ProductBLL productBLL = new ProductBLL();
    private JTable table;
    private JTextField nameField, quantityField, priceField;

    public ProductPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Product Information"));
        nameField = new JTextField(20);
        quantityField = new JTextField(20);
        priceField = new JTextField(20);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        table = new JTable();
        refreshTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(850, 300));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Product List"));

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                nameField.setText(table.getValueAt(row, 1).toString());
                quantityField.setText(table.getValueAt(row, 2).toString());
                priceField.setText(table.getValueAt(row, 3).toString());
            }
        });

        addButton.addActionListener(e -> {
            try {
                String name = nameField.getText();
                int quantity = Integer.parseInt(quantityField.getText());
                double price = Double.parseDouble(priceField.getText());
                Product p = new Product(0, name, quantity, price);
                productBLL.insertProduct(p);
                refreshTable();
                clearFields();
            } catch (NumberFormatException ex) {
                showError("Quantity must be integer and Price must be numeric.");
            }
        });

        updateButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                try {
                    int id = Integer.parseInt(table.getValueAt(row, 0).toString());
                    String name = nameField.getText();
                    int quantity = Integer.parseInt(quantityField.getText());
                    double price = Double.parseDouble(priceField.getText());
                    Product p = new Product(id, name, quantity, price);
                    productBLL.updateProduct(p);
                    refreshTable();
                    clearFields();
                } catch (NumberFormatException ex) {
                    showError("Invalid number format.");
                }
            }
        });

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(table.getValueAt(row, 0).toString());
                int confirm = JOptionPane.showConfirmDialog(this, "Delete product with ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    productBLL.deleteProduct(id);
                    refreshTable();
                    clearFields();
                }
            }
        });

        add(formPanel);
        add(buttonPanel);
        add(scrollPane);
    }

    private void refreshTable() {
        List<Product> products = productBLL.findAll();
        table.setModel(TableGenerator.generateTableModel(products));
    }

    private void clearFields() {
        nameField.setText("");
        quantityField.setText("");
        priceField.setText("");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
