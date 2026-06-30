package Controllers.Admin;

import Models.Model;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.Date;
import java.util.ResourceBundle;

public class CreateAdminController implements Initializable {
    public TextField fNameAdmin_fld;
    public TextField lNameAdmin_fld;
    public TextField cpfAdmin_fld;
    public DatePicker dataNascAdmin_datePicker;
    public TextField telefoneAdmin_fld;
    public TextField passwordAdmin_fld;
    public CheckBox adminID_box;
    public Label adminID_lbl;
    public Button create_admin_btn;
    public Label errorAdmin_lbl;

    private String AdminID;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        create_admin_btn.setOnAction(event -> createAdmin());
        adminID_box.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                AdminID = CreateAdminID();
                onCreateAdminID();
            }
        });
    }

    private void createAdmin() {
        String nome = fNameAdmin_fld.getText();
        String sobrenome = lNameAdmin_fld.getText();
        String cpf = cpfAdmin_fld.getText();
        LocalDate dataNasc = dataNascAdmin_datePicker.getValue();
        String telefone = telefoneAdmin_fld.getText();
        String username = adminID_lbl.getText(); // ← gerado automaticamente
        String password = passwordAdmin_fld.getText();

        try {
            Model.getInstance().getDatabaseDriver().createAdmin(
                    username, password, nome, sobrenome, cpf, telefone, dataNasc
            );
            errorAdmin_lbl.setStyle("-fx-text-fill: blue; -fx-font-size: 1.3; font-weight: bold");
            errorAdmin_lbl.setText("Admin criado com sucesso");
            emptyFieldsAdmin();
        } catch (Exception e) {
            e.printStackTrace();
            errorAdmin_lbl.setStyle("-fx-text-fill: red; -fx-font-size: 1.3; font-weight: bold");
            errorAdmin_lbl.setText("Erro ao criar admin");
        }
    }

    private void onCreateAdminID (){
        if(fNameAdmin_fld.getText() != null & lNameAdmin_fld.getText() != null) {
            adminID_lbl.setText(AdminID);
        }
    }

    private String CreateAdminID(){
        int id = Model.getInstance().getDatabaseDriver().getLastAdminId() +1;
        char fchar = Character.toLowerCase(fNameAdmin_fld.getText().charAt(0));
        return "@"+fchar+lNameAdmin_fld.getText()+id;
    }

    private void emptyFieldsAdmin() {
        fNameAdmin_fld.setText("");
        lNameAdmin_fld.setText("");
        cpfAdmin_fld.setText("");
        dataNascAdmin_datePicker.setValue(null);
        telefoneAdmin_fld.setText("");
        passwordAdmin_fld.setText("");
        adminID_lbl.setText("");
        adminID_box.setSelected(false);
    }

}
