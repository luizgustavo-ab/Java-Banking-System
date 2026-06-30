package Controllers.Admin;

import Models.Client;
import Models.Model;
import Views.ClientCellFactory; // Certifique-se de que o import está correto
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientsController implements Initializable {
    public ListView<Client> clients_listview;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initClientsList();
        clients_listview.setItems(Model.getInstance().getClients());
        // Aqui a ClientCellFactory é usada para criar cada célula da lista
        clients_listview.setCellFactory(e -> new ClientCellFactory());
    }

    private void initClientsList(){
        if (Model.getInstance().getClients().isEmpty()){
            Model.getInstance().setClients();
        }
    }
}