package Models;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Client {

    private final StringProperty firstName;
    private final StringProperty lastName;
    private final StringProperty  payeeAddress;
    private final ObjectProperty<Account> checkingAccount;
    private final ObjectProperty<Account> savingsAccount;
    private final ObjectProperty<LocalDate> dateCreated;

    public Client(String fName, String lName, String pAddress, Account cAccount, Account sAccount, LocalDate dateCreated) {
        this.firstName = new SimpleStringProperty(this,"firstName",fName);
        this.lastName = new SimpleStringProperty(this,"lastName",lName);
        this.payeeAddress = new SimpleStringProperty(this,"payeeAddress",pAddress);
        this.checkingAccount = new SimpleObjectProperty<>(this,"contaCorrente",cAccount);
        this.savingsAccount = new SimpleObjectProperty<>(this,"contaPoupanca", sAccount);
        this.dateCreated = new SimpleObjectProperty<>(this,"dateCreated",dateCreated);
    }

    public StringProperty firstNameProperty() { return firstName; }

    public StringProperty lastNameProperty() { return lastName; }

    public StringProperty payeeAddressProperty() { return payeeAddress; }

    public ObjectProperty<Account> checkingAccountProperty() { return checkingAccount; }

    public ObjectProperty<Account> savingsAccountProperty() { return savingsAccount; }

    public ObjectProperty<LocalDate> dateProperty() { return dateCreated; }

    public String getFirstName() { return firstName.get(); }
    public String getLastName() { return lastName.get(); }
    public String getPayeeAddress() { return payeeAddress.get(); }
    public Account getCheckingAccount() { return checkingAccount.get(); }
    public Account getSavingsAccount() { return savingsAccount.get(); }
    public LocalDate getDateCreated() { return dateCreated.get(); }

    // Setters (opcional, se quiser modificar os dados depois)
    public void setFirstName(String fName) { firstName.set(fName); }
    public void setLastName(String lName) { lastName.set(lName); }
    public void setPayeeAddress(String address) { payeeAddress.set(address); }
    public void setCheckingAccount(Account cAccount) { checkingAccount.set(cAccount); }
    public void setSavingsAccount(Account sAccount) { savingsAccount.set(sAccount); }
    public void setDateCreated(LocalDate date) { dateCreated.set(date); }
}
