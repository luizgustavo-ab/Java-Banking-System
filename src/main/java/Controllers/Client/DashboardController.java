package Controllers.Client;

import Models.Client;
import Models.Model;
import Models.Transaction;
import Views.ClientCellFactory;
import Views.TransactionCellFactory;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.net.URL;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {
    public Text user_name;
    public Label login_date;
    public Label checking_bal;
    public Label checking_acc_num;
    public Label savings_bal;
    public Label savings_acc_num;
    public Label income_lbl;
    public Label expense_lbl;
    public ListView<Transaction> transaction_listview;
    public TextField payee_fld;
    public TextField amount_fld;
    public TextArea message_fld;
    public Button send_money_btn;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bindData();
        initLatestTransactionsList();
        transaction_listview.setItems(Model.getInstance().getLatestTransactions());
        transaction_listview.setCellFactory(e -> new TransactionCellFactory());
        send_money_btn.setOnAction(event -> onSendMoney());
        accountSummary();
        startTransactionUpdater();
    }

    private void bindData() {
        user_name.textProperty().bind(Bindings.concat("hi, ").concat(Model.getInstance().getClient().firstNameProperty()));
        login_date.setText("today, "+ LocalDate.now());
        checking_bal.textProperty().bind(Model.getInstance().getClient().checkingAccountProperty().get().balanceProperty().asString());
        checking_acc_num.textProperty().bind(Model.getInstance().getClient().checkingAccountProperty().get().accountNumberProperty());
        savings_bal.textProperty().bind(Model.getInstance().getClient().savingsAccountProperty().get().balanceProperty().asString());
        savings_acc_num.textProperty().bind(Model.getInstance().getClient().savingsAccountProperty().get().accountNumberProperty());
    }

    private void initLatestTransactionsList(){
        if (Model.getInstance().getLatestTransactions().isEmpty()){
            Model.getInstance().setLatestTransactions();
        }
    }

    private void onSendMoney(){
        String receiver = payee_fld.getText();
        double amount = Double.parseDouble(amount_fld.getText());
        String message = message_fld.getText();
        String sender = Model.getInstance().getClient().payeeAddressProperty().get();
        ResultSet resultSet = Model.getInstance().getDatabaseDriver().searchClient(receiver);
        try{
            if (resultSet.next()){
                Model.getInstance().getDatabaseDriver().updateBalance(receiver,amount,"ADD");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        //subtract from sender savings account
        Model.getInstance().getDatabaseDriver().updateBalance(sender,amount,"SUBTRACT");
        //update the savings account balance in the client object
        Model.getInstance().getClient().checkingAccountProperty().get().setBalance(Model.getInstance().getDatabaseDriver().getCheckingAccountBalance(sender));
        //record new transaction
        Model.getInstance().getDatabaseDriver().newTransaction(sender,receiver,amount,message);
        //clear the fields
        payee_fld.setText("");
        amount_fld.setText("");
        message_fld.setText("");
        Model.getInstance().setLatestTransactions();
        transaction_listview.setItems(Model.getInstance().getLatestTransactions());
        accountSummary();
    }

    //method calculates all expenses and income
    private void accountSummary(){
        double income =0;
        double expenses =0;
        if(Model.getInstance().getAllTransactions().isEmpty()){
            Model.getInstance().setAllTransactions();
        }
        for (Transaction transaction : Model.getInstance().getAllTransactions()) {
            if (transaction.senderProperty().get().equals(Model.getInstance().getClient().payeeAddressProperty().get())){
                expenses = expenses + transaction.amountProperty().get();
            }else {
                income = income + transaction.amountProperty().get();
            }
        }
        income_lbl.setText("+ $" + income);
        expense_lbl.setText("- $" + expenses);
    }

    private void startTransactionUpdater() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(5), event -> {
                    // Atualiza a lista de transações
                    Model.getInstance().setLatestTransactions();
                    // Atualiza a lista visual (se necessário, mas como ela está ligada, pode ser automático)
                    transaction_listview.setItems(Model.getInstance().getLatestTransactions());

                    // Atualiza income e expense
                    accountSummary();
                })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

}
