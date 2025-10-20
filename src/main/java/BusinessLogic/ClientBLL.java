package BusinessLogic;

import DataAccess.ClientDAO;
import Model.Client;

import java.util.List;

/**
 * Client BLL
 */

public class ClientBLL {
    private final ClientDAO clientDAO = new ClientDAO();

    public Client insertClient(Client client) {
        return clientDAO.insert(client);
    }

    public Client updateClient(Client client) {
        return clientDAO.update(client);
    }

    public void deleteClient(int id) {
        clientDAO.delete(id);
    }

    public Client findById(int id) {
        return clientDAO.findById(id);
    }

    public List<Client> findAll() {
        return clientDAO.findAll();
    }
}