package Models;

import Views.AccountType;
import Views.ViewFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.ResultSet;

import java.sql.Statement;
import java.time.LocalDate;

public class Model {
    private static Model model;
    private final ViewFactory viewFactory;
    private final DatabaseDriver databaseDriver;

    //client data section
    private final Client client;
    private boolean clientLoginSuccessFlag;
    private final ObservableList<Transaction> latestTransactions;
    private final ObservableList<Transaction> allTransactions;


    //admin data section
    private final Admin admin;
    private boolean adminLoginSuccessFlag;
    private final ObservableList<Client> clients;


    private Model(){
        this.viewFactory = new ViewFactory();
        this.databaseDriver = new DatabaseDriver();
        //client data section
        this.clientLoginSuccessFlag = false;
        this.client = new Client("","","",null,null,null);
        this.latestTransactions = FXCollections.observableArrayList();
        this.allTransactions = FXCollections.observableArrayList();
        //admin data section
        this.admin = new Admin("","","","","",LocalDate.now());
        this.adminLoginSuccessFlag = false;
        this.clients = FXCollections.observableArrayList();
    }

    public static synchronized Model getInstance(){
        if(model == null){
            model = new Model();
        }
        return model;
    }
    public ViewFactory getViewFactory() {
        return viewFactory;
    }

    public DatabaseDriver getDatabaseDriver() {return databaseDriver;}


    /*
     * client method section
     * */

    public boolean getClientLoginSuccessFlag() {return this.clientLoginSuccessFlag;}

    public void setClientLoginSuccessFlag(boolean flag) {this.clientLoginSuccessFlag = flag;}

    public Client getClient() {
        return this.client;
    }

    public void evaluateClientCred(String pAddress, String password){
        CheckingAccount checkingAccount;
        SavingsAccount savingsAccount;
        ResultSet resultSet = databaseDriver.getClientData(pAddress, password);
        try {
            if(resultSet.next()){
                this.client.firstNameProperty().set(resultSet.getString("firstName"));
                this.client.lastNameProperty().set(resultSet.getString("lastName"));
                this.client.payeeAddressProperty().set(resultSet.getString("payeeAddress"));
                String[] dateParts = resultSet.getString("date").split("-");
                LocalDate date = LocalDate.of(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2]));
                this.client.dateProperty().set(date);
                checkingAccount = getCheckingAccount(pAddress);
                savingsAccount = getSavingsAccount(pAddress);
                this.client.checkingAccountProperty().set(checkingAccount);
                this.client.savingsAccountProperty().set(savingsAccount);
                this.clientLoginSuccessFlag = true;
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private void prepareTransactions(ObservableList<Transaction> transactions, int limit) {
        ResultSet resultSet = databaseDriver.getTransactions(this.client.payeeAddressProperty().get(), limit);

        if (resultSet == null) {
            System.err.println("Erro: resultSet retornou null. Verifique a consulta SQL e a conexão com o banco.");
            return;
        }

        try {
            while (resultSet.next()) {
                String sender = resultSet.getString("sender");
                String receiver = resultSet.getString("receiver");
                double amount = resultSet.getDouble("amount");

                // Usa Timestamp corretamente
                LocalDate date = resultSet.getTimestamp("Date").toLocalDateTime().toLocalDate();

                String message = resultSet.getString("Message");

                transactions.add(new Transaction(sender, receiver, amount, date, message));
            }
        } catch (Exception e) {
            System.err.println("Erro ao preparar transações:");
            e.printStackTrace();
        }
    }

    public void setLatestTransactions(){
        latestTransactions.clear();
        prepareTransactions(latestTransactions, 10);
    }

    public ObservableList<Transaction> getLatestTransactions() {
        return latestTransactions;
    }

    public void setAllTransactions(){
        allTransactions.clear();
        prepareTransactions(this.allTransactions, 100);
    }

    public ObservableList<Transaction> getAllTransactions() {
        return allTransactions;
    }

    /*
    admin method section
    * */



    public boolean getAdminLoginSuccessFlag() {return this.adminLoginSuccessFlag;}

    public void setAdminLoginSuccessFlag(boolean adminLoginSuccessFlag) {
        this.adminLoginSuccessFlag = adminLoginSuccessFlag;
    }

    public void evaluateAdminCred(String username, String password) {
        ResultSet resultSet = databaseDriver.getAdminData(username, password);
        try {
            if(resultSet.next()){
                this.adminLoginSuccessFlag = true;
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public ObservableList<Client> getClients() {
        return clients;
    }

    public void setClients(){
        CheckingAccount checkingAccount;
        SavingsAccount savingsAccount;
        ResultSet resultSet = databaseDriver.getAllClientsData();
        try{
            while(resultSet.next()){
                String fName = resultSet.getString("firstName");
                String lName = resultSet.getString("lastName");
                String pAddress = resultSet.getString("payeeAddress");
                String[] dateParts = resultSet.getString("date").split("-");
                LocalDate date = LocalDate.of(Integer.parseInt(dateParts[0]), Integer.parseInt(dateParts[1]), Integer.parseInt(dateParts[2]));
                checkingAccount = getCheckingAccount(pAddress);
                savingsAccount = getSavingsAccount(pAddress);
                clients.add(new Client(fName,lName,pAddress,checkingAccount,savingsAccount,date));
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }


    public ObservableList<Client> searchClient(String pAddress){
        ObservableList<Client> searchResults = FXCollections.observableArrayList();
        ResultSet resultSet = databaseDriver.searchClient(pAddress);
        try{
            if (resultSet.next()) {
                CheckingAccount checkingAccount = getCheckingAccount(pAddress);
                SavingsAccount savingsAccount = getSavingsAccount(pAddress);

                String fName = resultSet.getString("firstName");
                String lName = resultSet.getString("lastName");
                String[] dateParts = resultSet.getString("date").split("-");
                LocalDate date = LocalDate.of(
                        Integer.parseInt(dateParts[0]),
                        Integer.parseInt(dateParts[1]),
                        Integer.parseInt(dateParts[2])
                );

                searchResults.add(new Client(fName, lName, pAddress, checkingAccount, savingsAccount, date));
            } else {
                System.out.println("Nenhum cliente encontrado para o endereço: " + pAddress);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return searchResults;
    }

    /*
     * utility methods section
     * */

    public CheckingAccount getCheckingAccount(String pAdress) {
        CheckingAccount account = null;
        ResultSet resultSet = databaseDriver.getCheckingAccountData(pAdress);
        try{
            if (resultSet.next()) { // mover o cursor para a primeira linha
                String num = resultSet.getString("AccountNumber");
                int tLimit = (int) resultSet.getDouble("TransactionLimit");
                double balance = resultSet.getDouble("Balance");
                account = new CheckingAccount(pAdress, num, balance, tLimit);
            } else {
                System.out.println("Nenhuma conta corrente encontrada para o endereço: " + pAdress);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return account;
    }

    public SavingsAccount getSavingsAccount(String pAdress) {
        SavingsAccount account = null;
        ResultSet resultSet = databaseDriver.getSavingsAccountData(pAdress);
        try{
            if (resultSet.next()) { // mover o cursor para a primeira linha
                String num = resultSet.getString("AccountNumber");
                int wLimit = (int) resultSet.getDouble("WithdrawalLimit");
                double balance = resultSet.getDouble("Balance");
                account = new SavingsAccount(pAdress, num, balance, wLimit);
            } else {
                System.out.println("Nenhuma conta poupança encontrada para o endereço: " + pAdress);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return account;
    }


}
