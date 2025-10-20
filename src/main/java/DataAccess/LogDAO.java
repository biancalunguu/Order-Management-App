package DataAccess;

import Model.Bill;
import Connection.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Log DAO
 */

public class LogDAO {
    private static final Logger LOGGER = Logger.getLogger(LogDAO.class.getName());

    public void insert(Bill bill) {
        String query = "INSERT INTO log (order_id, bill_text) VALUES (?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, bill.order_id());
            stmt.setString(2, bill.bill_text());
            stmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.warning("LogDAO: Error inserting bill - " + e.getMessage());
        }
    }

    public List<Bill> findAll() {
        List<Bill> list = new ArrayList<>();
        String query = "SELECT * FROM log";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int orderId = rs.getInt("order_id");
                String text = rs.getString("bill_text");
                list.add(new Bill(orderId, text));
            }

        } catch (SQLException e) {
            LOGGER.warning("LogDAO: Error reading bills - " + e.getMessage());
        }
        return list;
    }
}
