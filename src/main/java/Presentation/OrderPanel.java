package Presentation;

import BusinessLogic.ClientBLL;
import BusinessLogic.OrderBLL;
import BusinessLogic.ProductBLL;
import Model.Client;
import Model.Order;
import Model.Product;

import javax.swing.*;
import java.awt.*;

/**
 * Order panel
 */

public class OrderPanel extends JPanel {
    private final ClientBLL clientBLL = new ClientBLL();
    private final ProductBLL productBLL = new ProductBLL();
    private final OrderBLL orderBLL = new OrderBLL();

    public OrderPanel() {
        setLayout(new GridLayout(5, 2, 10, 10));

        JComboBox<Client> clientBox = new JComboBox<>();
        JComboBox<Product> productBox = new JComboBox<>();
        JTextField quantityField = new JTextField();
        JButton orderButton = new JButton("Place Order");
        JLabel statusLabel = new JLabel();

        clientBLL.findAll().forEach(clientBox::addItem);
        productBLL.findAll().forEach(productBox::addItem);

        add(new JLabel("Select Client:"));
        add(clientBox);
        add(new JLabel("Select Product:"));
        add(productBox);
        add(new JLabel("Quantity:"));
        add(quantityField);
        add(orderButton);
        add(statusLabel);

        orderButton.addActionListener(e -> {
            Client c = (Client) clientBox.getSelectedItem();
            Product p = (Product) productBox.getSelectedItem();
            int qty;
            try {
                qty = Integer.parseInt(quantityField.getText());
                String result = orderBLL.createOrder(new Order(0, c.getId(), p.getId(), qty));
                statusLabel.setText(result);
            } catch (NumberFormatException ex) {
                statusLabel.setText("Invalid quantity");
            }
        });
    }
}
