package Models;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class Admin {
    private final StringProperty fNameAdmin;
    private final StringProperty lNameAdmin;
    private final StringProperty cpfAdmin;
    private final StringProperty telefoneAdmin;
    private final StringProperty AdminId;
    private final ObjectProperty<LocalDate> DataNasc;


    public Admin(String fNameAdmin, String lNameAdmin, String cpfAdmin, String telefoneAdmin, String AdminId, LocalDate DataNasc) {
        this.fNameAdmin = new SimpleStringProperty(this,"firstName",fNameAdmin);
        this.lNameAdmin = new SimpleStringProperty(this,"lastName",lNameAdmin);
        this.cpfAdmin = new SimpleStringProperty(this,"cpf",cpfAdmin);
        this.telefoneAdmin = new SimpleStringProperty(this,"telefone",telefoneAdmin);
        this.AdminId = new SimpleStringProperty(this,"AdminId",AdminId);
        this.DataNasc = new SimpleObjectProperty<>(this,"DataNasc",DataNasc);
    }

    public StringProperty fNameAdminProperty() { return fNameAdmin; }

    public StringProperty lNameAdminProperty() { return lNameAdmin; }

    public StringProperty cpfAdminProperty() { return cpfAdmin; }

    public StringProperty telefoneAdminProperty() { return telefoneAdmin; }

    public StringProperty adminIdProperty() { return AdminId; }

    public ObjectProperty<LocalDate> dataNascProperty() { return DataNasc; }
}
