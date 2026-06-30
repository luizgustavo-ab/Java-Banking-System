package Controllers.Client;

import Models.DatabaseDriver;
import Models.Model;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class AccountsController implements Initializable {
    public Label ch_acc_num;
    public Label transaction_limit;
    public Label ch_acc_date;
    public Label ch_acc_bal;
    public Label sv_acc_num;
    public Label withdrawal_limit;
    public Label sv_acc_date;
    public Label sv_acc_bal;
    public TextField amount_to_sv;
    public Button trans_to_sv_btn;
    public TextField amount_to_ch;
    public Button trans_to_cv_btn;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        trans_to_sv_btn.setOnAction(e -> transferToSavings());
        trans_to_cv_btn.setOnAction(e -> transferToChecking());
    }

    private void transferToSavings() {
        try {
            double valor = Double.parseDouble(amount_to_sv.getText());
            if (valor <= 0) {
                System.out.println("Valor inválido para transferência.");
                return;
            }

            String endereco = Model.getInstance().getClient().payeeAddressProperty().get();
            Model.getInstance().getDatabaseDriver().subtractFromAccount(endereco, valor, "CORRENTE");
            Model.getInstance().getDatabaseDriver().addToAccount(endereco, valor, "POUPANCA");

            System.out.println("Transferência da corrente para a poupança concluída.");
            amount_to_sv.clear();
        } catch (NumberFormatException e) {
            System.out.println("Digite um número válido.");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void transferToChecking() {
        try {
            double valor = Double.parseDouble(amount_to_ch.getText());
            if (valor <= 0) {
                System.out.println("Valor inválido para transferência.");
                return;
            }

            String endereco = Model.getInstance().getClient().payeeAddressProperty().get();
            Model.getInstance().getDatabaseDriver().subtractFromAccount(endereco, valor, "POUPANCA");
            Model.getInstance().getDatabaseDriver().addToAccount(endereco, valor, "CORRENTE");

            System.out.println("Transferência da poupança para a corrente concluída.");
            amount_to_ch.clear();
        } catch (NumberFormatException e) {
            System.out.println("Digite um número válido.");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
