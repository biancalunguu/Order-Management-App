package Presentation;

import BusinessLogic.ClientBLL;
import Model.Client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Customer Panel
 */


public class CustomerPanel extends JPanel {
    private final ClientBLL clientBLL = new ClientBLL();
    private JTable table;
    private JTextField nameField, emailField, addressField;

    public CustomerPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Client Information"));
        nameField = new JTextField(20);
        emailField = new JTextField(20);
        addressField = new JTextField(20);

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);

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
        scrollPane.setBorder(BorderFactory.createTitledBorder("Client List"));

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                nameField.setText(table.getValueAt(row, 1).toString());
                emailField.setText(table.getValueAt(row, 2).toString());
                addressField.setText(table.getValueAt(row, 3).toString());
            }
        });

        addButton.addActionListener(e -> {
            Client c = new Client(0, nameField.getText(), emailField.getText(), addressField.getText());
            clientBLL.insertClient(c);
            refreshTable();
            clearFields();
        });

        updateButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(table.getValueAt(row, 0).toString());
                Client c = new Client(id, nameField.getText(), emailField.getText(), addressField.getText());
                clientBLL.updateClient(c);
                refreshTable();
                clearFields();
            }
        });

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(table.getValueAt(row, 0).toString());
                int confirm = JOptionPane.showConfirmDialog(this, "Delete client with ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    clientBLL.deleteClient(id);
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
        List<Client> clients = clientBLL.findAll();
        table.setModel(TableGenerator.generateTableModel(clients));
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        addressField.setText("");
    }
}
