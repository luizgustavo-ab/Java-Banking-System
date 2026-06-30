package Views;

import Controllers.Admin.ClientCellController; // Importe seu ClientCellController
import Models.Client;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ListCell;
import java.io.IOException;

public class ClientCellFactory extends ListCell<Client> {

    @Override
    protected void updateItem(Client client, boolean empty) {
        super.updateItem(client, empty);
        if (empty || client == null) {
            setText(null);
            setGraphic(null);
        } else {
            try {
                // Carrega o FXML da célula
                // O caminho deve ser relativo ao classpath. Se seus FXMLs estão em 'src/main/resources/Fxml/Admin/',
                // o caminho é '/Fxml/Admin/ClientCell.fxml'.
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Admin/ClientCell.fxml"));
                // Cria uma nova instância do ClientCellController, passando o objeto Client
                ClientCellController controller = new ClientCellController(client);
                loader.setController(controller); // Define o controlador para este FXMLLoader
                setGraphic(loader.load()); // Carrega o FXML e define como o conteúdo gráfico da célula
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("Erro ao carregar ClientCell.fxml para o cliente: " + client.payeeAddressProperty().get());
            }
        }
    }
}