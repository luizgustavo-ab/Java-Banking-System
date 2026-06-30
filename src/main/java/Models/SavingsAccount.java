package Models;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty; // Importe IntegerProperty
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty; // Importe SimpleIntegerProperty

public class SavingsAccount extends Account {

    private final IntegerProperty withdrawalLimit; // Mude para IntegerProperty, se for o caso

    public SavingsAccount(String owner, String accountNumber, double balance, int wlimit) { // Adicione int wlimit
        super(owner, accountNumber, balance);
        this.withdrawalLimit = new SimpleIntegerProperty(this, "withdrawal limit", wlimit); // Inicialize
    }

    public IntegerProperty withdrawalLimitProperty(){return withdrawalLimit;} // Adicione o método property

    public int getWithdrawalLimit() { return withdrawalLimit.get(); } // Adicione o getter, se necessário

    @Override
    public String toString() {
        return accountNumberProperty().get();
    }
}