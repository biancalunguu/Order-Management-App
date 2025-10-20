package BusinessLogic;

import DataAccess.*;
import Model.*;

import java.util.List;

/**
 * Order BLL
 */

public class OrderBLL {
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final LogDAO logDAO = new LogDAO();

    public String createOrder(Order order) {

        Product product = productDAO.findById(order.getProduct_id());
        if (product == null) {
            return "Product not found.";
        }

        if (order.getQuantity() > product.getQuantity()) {
            return "Under-stock: not enough product quantity.";
        }
        Order insertedOrder = orderDAO.insert(order);


        product.setQuantity(product.getQuantity() - order.getQuantity());
        productDAO.update(product);

        String billText = String.format(
                "Order ID: %d \nClient ID: %d \nProduct ID: %d \nQuantity: %d \nTotal: $%.2f",
                insertedOrder.getId(),
                insertedOrder.getClient_id(),
                insertedOrder.getProduct_id(),
                insertedOrder.getQuantity(),
                insertedOrder.getQuantity() * product.getPrice()
        );
        Bill bill = new Bill(insertedOrder.getId(), billText);
        logDAO.insert(bill);

        return "Order placed successfully.";
    }

    public List<Order> findAll() {
        return orderDAO.findAll();
    }
}
