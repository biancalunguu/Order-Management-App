package Presentation;

import javax.swing.*;

/**
 * main view
 */

public class MainView extends JFrame {
    public MainView() {
        setTitle("Warehouse Management");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        tabs.add("Customers", new CustomerPanel());
        tabs.add("Products", new ProductPanel());
        tabs.add("Orders", new OrderPanel());
        tabs.add("Bills", new BillPanel());


        add(tabs);
        setVisible(true);
    }

    public static void main(String[] args) {
        new MainView();
    }
}
