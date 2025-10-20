package Presentation;

import BusinessLogic.BillBLL;
import Model.Bill;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Bill Pannel
 */

public class BillPanel extends JPanel {
    private final BillBLL billBLL = new BillBLL();
    private JTable billTable;

    public BillPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Bill History", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        billTable = new JTable();
        refreshTable();

        JScrollPane scrollPane = new JScrollPane(billTable);
        scrollPane.setPreferredSize(new Dimension(850, 400));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Log Table: All Bills"));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void refreshTable() {
        List<Bill> bills = billBLL.findAll();
        billTable.setModel(TableGenerator.generateTableModel(bills));
    }
}
