package BusinessLogic;

import DataAccess.LogDAO;
import Model.Bill;

import java.util.List;

/**
 * Bill BLL
 */

public class BillBLL {
    private final LogDAO logDAO = new LogDAO();

    public List<Bill> findAll() {
        return logDAO.findAll();
    }
}
