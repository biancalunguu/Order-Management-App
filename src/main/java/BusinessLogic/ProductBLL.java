package BusinessLogic;

import DataAccess.ProductDAO;
import Model.Product;

import java.util.List;

/**
 * Product BLL
 */

public class ProductBLL {
    private final ProductDAO productDAO = new ProductDAO();

    public Product insertProduct(Product product) {
        return productDAO.insert(product);
    }

    public Product updateProduct(Product product) {
        return productDAO.update(product);
    }

    public void deleteProduct(int id) {
        productDAO.delete(id);
    }

    public Product findById(int id) {
        return productDAO.findById(id);
    }

    public List<Product> findAll() {
        return productDAO.findAll();
    }
}
