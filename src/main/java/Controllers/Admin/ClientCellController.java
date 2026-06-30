package Controllers.Admin;

import Models.Client;
import Models.DatabaseDriver; // Importe seu DatabaseDriver
import Models.Model; // Para atualizar a lista após a exclusão
import javafx.fxml.FXML; // Certifique-se de que este import está lá
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import java.net.URL;
import java.util.ResourceBundle;

public class ClientCellController implements Initializable {

    @FXML // Adicione @FXML para que o FXML possa injetar os componentes
    private Label fName_lbl;
    @FXML
    private Label lName_lbl;
    @FXML
    private Label pAddress_lbl; // Este será o PayeeAddress do cliente
    @FXML
    private Label ch_acc_lbl;
    @FXML
    private Label sv_acc_lbl;
    @FXML
    private Label date_lbl;
    @FXML
    private Button delete_btn; // Seu botão de deletar existente na célula

    private Client client; // O objeto Client associado a esta célula
    // Remova a instância direta de DatabaseDriver aqui para usar a do Model
    // private DatabaseDriver dbDriver; // <--- REMOVA ESTA LINHA OU COMENTE

    public ClientCellController(Client client) {
        this.client = client;
        // Remova a inicialização de dbDriver aqui
        // this.dbDriver = new DatabaseDriver(); // <--- REMOVA ESTA LINHA OU COMENTE
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Popula as labels com os dados do cliente
        fName_lbl.setText(client.firstNameProperty().get()); // Use .get() para String
        lName_lbl.setText(client.lastNameProperty().get()); // Use .get() para String
        pAddress_lbl.setText("@" + client.payeeAddressProperty().get()); // Prefixo '@' como no seu FXML

        // **Ajuste aqui:** Se seus objetos Account (CheckingAccount, SavingsAccount)
        // armazenam apenas o número da conta, use .getAccountNumber().
        // Certifique-se de que client.getCheckingAccount() e client.getSavingsAccount()
        // não retornem null antes de chamar .getAccountNumber().
        if (client.getCheckingAccount() != null) {
            ch_acc_lbl.setText(client.getCheckingAccount().getAccountNumber());
        } else {
            ch_acc_lbl.setText("N/A"); // Ou outro texto para contas inexistentes
        }
        if (client.getSavingsAccount() != null) {
            sv_acc_lbl.setText(client.getSavingsAccount().getAccountNumber());
        } else {
            sv_acc_lbl.setText("N/A"); // Ou outro texto para contas inexistentes
        }

        // Ajuste conforme o tipo de 'Date' em Client. Se for LocalDate, use toString()
        // O nome do método para a data de criação no seu Client.java original era 'dateProperty()'.
        // O getter correspondente seria 'getDateCreated()', ou você pode acessar diretamente a property.
        date_lbl.setText(client.dateProperty().get().toString()); // Assuming getDateProperty() returns LocalDate

        // Configura a ação do botão de deletar para esta célula específica
        delete_btn.setOnAction(event -> handleDeleteClient());
    }

    private void handleDeleteClient() {
        String payeeAddress = client.getPayeeAddress(); // Pega o PayeeAddress do cliente desta célula

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmar Exclusão");
        confirmAlert.setHeaderText("Deletar Cliente " + client.getFirstName() + " " + client.getLastName() + "?");
        confirmAlert.setContentText("Esta ação é irreversível e pode afetar contas e transações associadas. Tem certeza?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                try {
                    // Use a instância do DatabaseDriver do Model (Singleton)
                    boolean deleted = Model.getInstance().getDatabaseDriver().deleteClient(payeeAddress);

                    if (deleted) {
                        showAlert(Alert.AlertType.INFORMATION, "Sucesso", "Cliente " + payeeAddress + " deletado com sucesso!");
                        // Remove o cliente da lista observável do modelo para atualizar a UI
                        // Esta linha é crucial para a interface do usuário se atualizar automaticamente.
                        Model.getInstance().getClients().remove(client);
                        // A ListView deve se atualizar automaticamente, mas se não, pode precisar de um refresh.
                    } else {
                        showAlert(Alert.AlertType.WARNING, "Falha", "Não foi possível deletar o cliente " + payeeAddress + ". Verifique se há dependências ou erro no banco.");
                    }
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Erro Inesperado", "Ocorreu um erro ao tentar deletar o cliente: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}