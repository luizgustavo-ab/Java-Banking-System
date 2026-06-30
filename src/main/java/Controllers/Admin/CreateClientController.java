package Controllers.Admin;

import Models.Model;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.Random;
import java.util.ResourceBundle;

public class CreateClientController implements Initializable {
    public TextField fName_fld;
    public TextField lName_fld;
    public TextField password_fld;
    public CheckBox pAdress_box;
    public Label pAdress_lbl;
    public CheckBox ch_acc_box;
    public TextField ch_amount_fld;
    public CheckBox sv_acc_box;
    public TextField sv_amount_fld;
    public Button create_client_btn;
    public Label error_lbl;
    public TextField cpf_fld;
    public TextField telefone_fld;
    public DatePicker dataNascimentoPicker;

    private String payeeAddress;
    private boolean createCheckingAccountFlag = false;
    private boolean createSavingsAccountFlag = false;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        create_client_btn.setOnAction(event -> createClient());
        pAdress_box.selectedProperty().addListener((observable, oldVal, newVal) -> {
            if (newVal) {
                payeeAddress = createPayeeAddress();
                onCreatePayeeAddress();

            }
        });
        ch_acc_box.selectedProperty().addListener((observable, oldVal, newVal) -> {
            if (newVal) {
                createCheckingAccountFlag = true;
            }
        });
        sv_acc_box.selectedProperty().addListener((observable, oldVal, newVal) -> {
            if (newVal) {
                createSavingsAccountFlag = true;
            }
        });
    }


    private void createClient() {
        //create Checking account/conta corrente
        if(createCheckingAccountFlag) {
            createAccount("Checking");
        }
        //create savings Account/conta poupanca
        if(createSavingsAccountFlag) {
            createAccount("Savings");
        }
        //create client
        String fName = fName_fld.getText();
        String lName = lName_fld.getText();
        String cpf = cpf_fld.getText();
        LocalDate dataNasc = dataNascimentoPicker.getValue();
        String telefone = telefone_fld.getText();
        String password = password_fld.getText();
        Model.getInstance().getDatabaseDriver().createClient(fName, lName, payeeAddress, password, LocalDate.now());
        error_lbl.setStyle("-fx-text-fill: blue; -fx-font-size: 1.3; font-weight: bold");
        error_lbl.setText("Client created");
        emptyFields();
    }

    private void createAccount(String accountType) {
        double balance = Double.parseDouble(ch_amount_fld.getText());
        //generate account number
        String firstSection = "3201";
        String lastSection = Integer.toString(new Random().nextInt(9999)+ 1000);
        String accountNumber = firstSection + " " + lastSection;
        //create the checking or savings account/conta corrente ou poupanca
        if (accountType.equals("Checking")){
            Model.getInstance().getDatabaseDriver().createCheckingAccount(payeeAddress, accountNumber, 10,balance);
        }else {
            Model.getInstance().getDatabaseDriver().createSavingsAccount(payeeAddress, accountNumber, 2000,balance);
        }
    }


    private void onCreatePayeeAddress() {
        if(fName_fld.getText() != null & lName_fld.getText() != null) {
            pAdress_lbl.setText(payeeAddress);
        }
    }

    private String createPayeeAddress() {
        int id = Model.getInstance().getDatabaseDriver().getLastClientsId() + 1;
        char fChar = Character.toLowerCase(fName_fld.getText().charAt(0));
        return "@"+fChar+lName_fld.getText()+id;
    }

    private void emptyFields() {
        fName_fld.setText("");
        lName_fld.setText("");
        password_fld.setText("");
        pAdress_box.setSelected(false);
        pAdress_lbl.setText("");
        ch_acc_box.setSelected(false);
        ch_amount_fld.setText("");
        sv_acc_box.setSelected(false);
        sv_amount_fld.setText("");
    }

}
