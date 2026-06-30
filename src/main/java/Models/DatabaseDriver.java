package Models;

import java.sql.*;
import java.time.LocalDate;

public class DatabaseDriver {
    private Connection connection;

    public DatabaseDriver() {
        //connect to database
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String dbUrl = System.getenv("DB_URL");
            String dbUser = System.getenv("DB_USER");
            String dbPassword = System.getenv("DB_PASSWORD");

            if (dbUrl == null || dbUser == null || dbPassword == null) {
                throw new SQLException("Database environment variables are not configured.");
            }

            this.connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            System.err.println("Erro ao conectar ao banco de dados: " + e.getMessage());
        }

    }




    /*
     * client section
     * */

    public ResultSet getClientData(String pAddress, String password) {
        ResultSet resultSet = null;
        try {
            String query = "SELECT * FROM Clients WHERE PayeeAddress = ? AND Password = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, pAddress);
            stmt.setString(2, password);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public ResultSet getTransactions(String pAddress, int limit) {
        ResultSet resultSet = null;
        try {
            String query = "SELECT * FROM Transactions WHERE Sender = ? OR Receiver = ? ORDER BY Date DESC LIMIT ?";
            PreparedStatement preparedStatement = this.connection.prepareStatement(query);
            preparedStatement.setString(1, pAddress);
            preparedStatement.setString(2, pAddress);
            preparedStatement.setInt(3, limit);
            resultSet = preparedStatement.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    //method returns savings account balance
    public double getSavingsAccountBalance(String pAddress) {
        double balance = 0.0;
        String sql = "SELECT Balance FROM SavingsAccounts WHERE Owner = ?";

        try (PreparedStatement statement = this.connection.prepareStatement(sql)) {
            statement.setString(1, pAddress);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                balance = resultSet.getDouble("Balance");
            } else {
                System.out.println("Nenhuma conta encontrada para: " + pAddress);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return balance;
    }

    public double getCheckingAccountBalance(String pAddress) {
        double balance = 0.0;
        String sql = "SELECT Balance FROM CheckingAccounts WHERE Owner = ?";

        try (PreparedStatement statement = this.connection.prepareStatement(sql)) {
            statement.setString(1, pAddress);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                balance = resultSet.getDouble("Balance");
            } else {
                System.out.println("Nenhuma conta encontrada para: " + pAddress);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return balance;
    }


    //method to add or subtract from balance given operation
    public void updateBalance(String pAddress, double amount, String operation) {
        String querySelect = "SELECT Balance FROM CheckingAccounts WHERE Owner = ?";
        String queryUpdate = "UPDATE CheckingAccounts SET Balance = ? WHERE Owner = ?";

        try (
                PreparedStatement selectStmt = this.connection.prepareStatement(querySelect);
                PreparedStatement updateStmt = this.connection.prepareStatement(queryUpdate)
        ) {
            selectStmt.setString(1, pAddress);
            ResultSet resultSet = selectStmt.executeQuery();

            if (resultSet.next()) {
                double currentBalance = resultSet.getDouble("Balance");
                double newBalance = currentBalance;

                if ("ADD".equalsIgnoreCase(operation)) {
                    newBalance += amount;
                } else if ("SUBTRACT".equalsIgnoreCase(operation)) {
                    if (currentBalance < amount) {
                        System.out.println("Erro: saldo insuficiente.");
                        return;
                    }
                    newBalance -= amount;
                } else {
                    System.out.println("Erro: operação inválida.");
                    return;
                }

                updateStmt.setDouble(1, newBalance);
                updateStmt.setString(2, pAddress);
                updateStmt.executeUpdate();
            } else {
                System.out.println("Erro: conta não encontrada para o endereço: " + pAddress);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void subtractFromAccount(String owner, double valor, String tipoConta) {
        String tabela = tipoConta.equalsIgnoreCase("CORRENTE") ? "checkingaccounts" :
                tipoConta.equalsIgnoreCase("POUPANCA") ? "savingsaccounts" : null;
        if (tabela == null) {
            System.out.println("Tipo de conta inválido em subtractFromAccount: " + tipoConta);
            return;
        }

        String sql = "UPDATE " + tabela + " SET balance = balance - ? WHERE owner = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, valor);
            stmt.setString(2, owner);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addToAccount(String owner, double valor, String tipoConta) {
        String tabela = tipoConta.equalsIgnoreCase("CORRENTE") ? "checkingaccounts" :
                tipoConta.equalsIgnoreCase("POUPANCA") ? "savingsaccounts" : null;
        if (tabela == null) {
            System.out.println("Tipo de conta inválido em addToAccount: " + tipoConta);
            return;
        }

        String sql = "UPDATE " + tabela + " SET balance = balance + ? WHERE owner = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, valor);
            stmt.setString(2, owner);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //creates and records new transaction
    public void newTransaction(String sender, String receiver, double amount, String message) {
        String sql = "INSERT INTO Transactions (Sender, Receiver, Amount, Date, Message) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql)) {
            stmt.setString(1, sender);
            stmt.setString(2, receiver);
            stmt.setDouble(3, amount);
            stmt.setDate(4, java.sql.Date.valueOf(LocalDate.now())); // data atual
            stmt.setString(5, message);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /*
     * admin section
     * */

    public ResultSet getAdminData(String username, String password) {
        Statement statement;
        ResultSet resultSet = null;
        try {
            statement = this.connection.createStatement();
            resultSet = statement.executeQuery("SELECT * FROM Admins WHERE Username='" + username + "' AND Password='" + password + "'");
        }catch (Exception e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    public void createClient(String fName, String lName, String pAddress, String password, LocalDate date) {
        Statement statement;
        try {
            statement = this.connection.createStatement();
            statement.executeUpdate("INSERT INTO " +
                    "Clients(FirstName, LastName, PayeeAddress, Password, Date) " +
                    "VALUES ('"+fName+"','"+lName+"', '"+pAddress+"', '"+password+"', '"+date.toString()+"');");

        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void createAdmin(String username, String password, String nome, String sobrenome, String cpf, String telefone, LocalDate dataNascimento) {
        String sql = "INSERT INTO Admins (username, password, nome, sobrenome, cpf, telefone, data_nascimento) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = this.connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, nome);
            stmt.setString(4, sobrenome);
            stmt.setString(5, cpf);
            stmt.setString(6, telefone);
            stmt.setDate(7, java.sql.Date.valueOf(dataNascimento));
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void createCheckingAccount(String owner, String number, double tlimit, double balance) {
        Statement statement;
        try {
            statement = this.connection.createStatement();
            statement.executeUpdate("INSERT INTO " +
                    "CheckingAccounts(Owner, Accountnumber,Transactionlimit,Balance )" +
                    "VALUES ('"+owner+"','"+number+"',"+tlimit+","+balance+")");
        }catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void createSavingsAccount(String owner, String number, double wlimit, double balance) {
        Statement statement;
        try {
            statement = this.connection.createStatement();
            statement.executeUpdate("INSERT INTO " +
                    "SavingsAccounts(Owner, Accountnumber,Withdrawallimit,Balance )" +
                    "VALUES ('"+owner+"','"+number+"',"+wlimit+","+balance+")");
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ResultSet getAllClientsData() {
        Statement statement;
        ResultSet resultSet = null;
        try{
            statement = this.connection.createStatement();
            resultSet = statement.executeQuery("SELECT * FROM Clients");
        }catch (SQLException e){
            e.printStackTrace();
        }
        return resultSet;
    }



    public void depositSavings(String pAddress, double amount) {
        Statement statement;
        try{
            statement = this.connection.createStatement();
            statement.executeUpdate("UPDATE SavingsAccounts SET Balance = Balance + " + amount + " WHERE Owner = '" + pAddress + "';");
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    /**
     * NOVO MÉTODO: Deleta um cliente do banco de dados pelo seu PayeeAddress.
     * Importante: Se outras tabelas (como CheckingAccounts, SavingsAccounts, Transactions)
     * têm chaves estrangeiras referenciando o PayeeAddress do cliente com ON DELETE RESTRICT,
     * você precisará deletar os registros nessas tabelas primeiro (ou configurar ON DELETE CASCADE).
     *
     * @param payeeAddress O PayeeAddress do cliente a ser deletado.
     * @return true se o cliente foi deletado com sucesso (pelo menos uma linha afetada), false caso contrário.
     */
    public boolean deleteClient(String payeeAddress) {
        // Sugestão importante: Se CheckingAccounts, SavingsAccounts e Transactions
        // têm chaves estrangeiras para Clients.PayeeAddress com ON DELETE RESTRICT,
        // VOCÊ PRECISA DELETAR OS REGISTROS NESSAS TABELAS PRIMEIRO,
        // OU AJUSTAR AS FKs PARA ON DELETE CASCADE NO SEU BANCO DE DADOS.
        // Caso contrário, esta operação falhará com um erro de violação de chave estrangeira.
        // Exemplo de como deletar primeiro (APENAS SE NECESSÁRIO E SE VOCÊ QUISER CASCATA MANUAL):
        /*
        try {
            // Deletar transações associadas
            String deleteTransactionsSql = "DELETE FROM Transactions WHERE Sender = ? OR Receiver = ?"; // Ajuste se for por conta, não por cliente direto
            try (PreparedStatement stmt = connection.prepareStatement(deleteTransactionsSql)) {
                stmt.setString(1, payeeAddress);
                stmt.setString(2, payeeAddress);
                stmt.executeUpdate();
                System.out.println("Transações associadas deletadas para " + payeeAddress);
            }

            // Deletar contas (Checking e Savings) associadas - pode ser um Statement.execute() ou dois PreparedStatement separados
            // String deleteAccountsSql = "DELETE FROM CheckingAccounts WHERE Owner = ?; DELETE FROM SavingsAccounts WHERE Owner = ?"; // Cuidado com múltiplos comandos
            String deleteCheckingSql = "DELETE FROM CheckingAccounts WHERE Owner = ?";
            try (PreparedStatement stmt = connection.prepareStatement(deleteCheckingSql)) {
                stmt.setString(1, payeeAddress);
                stmt.executeUpdate();
                System.out.println("Conta Corrente associada deletada para " + payeeAddress);
            }
            String deleteSavingsSql = "DELETE FROM SavingsAccounts WHERE Owner = ?";
            try (PreparedStatement stmt = connection.prepareStatement(deleteSavingsSql)) {
                stmt.setString(1, payeeAddress);
                stmt.executeUpdate();
                System.out.println("Conta Poupança associada deletada para " + payeeAddress);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao deletar dependências do cliente (pode ser Ignorado se ON DELETE CASCADE estiver no BD): " + e.getMessage());
            e.printStackTrace();
            //return false; // Se você quiser que falhe aqui se as dependências não puderem ser deletadas
        }
        */

        String sql = "DELETE FROM Clients WHERE PayeeAddress = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, payeeAddress);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Cliente com PayeeAddress " + payeeAddress + " deletado com sucesso.");
                return true;
            } else {
                System.out.println("Nenhum cliente deletado para o PayeeAddress " + payeeAddress + ". O cliente pode não existir.");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Erro SQL ao deletar cliente com PayeeAddress " + payeeAddress + ": " + e.getMessage());
            e.printStackTrace();
            // Você pode adicionar uma lógica mais específica aqui para diferentes tipos de erros SQL
            return false;
        }
    }

    /**
     * Método para fechar a conexão, importante para gerenciamento de recursos.
     * Considere chamar este método ao fechar a aplicação (ex: no método stop() da sua App.java).
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexão do DatabaseDriver fechada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão no DatabaseDriver: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /*
     * utility methods
     * */

    public ResultSet searchClient(String pAddress){
        Statement statement;
        ResultSet resultSet = null;
        try{
            statement = this.connection.createStatement();
            resultSet = statement.executeQuery("SELECT * FROM Clients WHERE PayeeAddress = '" + pAddress + "';");
        }catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }


    public int getLastClientsId () {
        Statement statement;
        ResultSet resultSet;
        int id =0;
        try{
            statement = this.connection.createStatement();
            // No MySQL, para o último ID AUTO_INCREMENT, você pode usar LAST_INSERT_ID()
            // Ou, se você tem uma tabela sqlite_sequence por algum motivo, certifique-se de que é a correta.
            // Para MySQL, talvez você queira "SELECT MAX(ClientId) FROM Clients;" ou "SELECT LAST_INSERT_ID();" após uma inserção.
            // O código abaixo parece mais para SQLite. Se for MySQL, ajuste.
            resultSet = statement.executeQuery("SELECT * FROM sqlite_sequence WHERE name='Clients';"); // <-- Cuidado: isso é para SQLite!
            if (resultSet.next()) {
                id = resultSet.getInt("seq");
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
        return id;
    }

    public ResultSet getCheckingAccountData(String pAdress) {
        Statement statement;
        ResultSet resultSet = null;
        try{
            statement = this.connection.createStatement();
            resultSet = statement.executeQuery("SELECT * FROM CheckingAccounts WHERE owner = '" + pAdress + "'");
        }catch (SQLException e){
            e.printStackTrace();
        }
        return resultSet;
    }


    public ResultSet getSavingsAccountData(String pAdress) {
        Statement statement;
        ResultSet resultSet = null;
        try{
            statement = this.connection.createStatement();
            resultSet = statement.executeQuery("SELECT * FROM SavingsAccounts WHERE owner = '" + pAdress + "'");
        }catch (SQLException e){
            e.printStackTrace();
        }
        return resultSet;
    }


    public int getLastAdminId() {
        int lastId = 0;
        String sql = "SELECT COUNT(*) FROM Admins";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                lastId = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lastId;
    }

}