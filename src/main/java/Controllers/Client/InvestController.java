package Controllers.Client;

import Models.Model;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;

public class InvestController implements Initializable {


    public Label savings_bal;
    public Label savings_acc_num;
    public Label checking_acc_num;
    public Label checking_bal;
    public LineChart chart;
    public DatePicker date_inicial;
    public DatePicker date_final;
    public TextField percent_fld;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        bindData();
        date_inicial.valueProperty().addListener((obs, oldDate, newDate) -> generateInvestmentChart());
        date_final.valueProperty().addListener((obs, oldDate, newDate) -> generateInvestmentChart());
        percent_fld.textProperty().addListener((obs, oldVal, newVal) -> generateInvestmentChart());
    }


    private void bindData() {
        checking_bal.textProperty().bind(Model.getInstance().getClient().checkingAccountProperty().get().balanceProperty().asString());
        checking_acc_num.textProperty().bind(Model.getInstance().getClient().checkingAccountProperty().get().accountNumberProperty());
        savings_bal.textProperty().bind(Model.getInstance().getClient().savingsAccountProperty().get().balanceProperty().asString());
        savings_acc_num.textProperty().bind(Model.getInstance().getClient().savingsAccountProperty().get().accountNumberProperty());
    }



    private void generateInvestmentChart() {
        LocalDate startDate = date_inicial.getValue();
        LocalDate endDate = date_final.getValue();

        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            chart.getData().clear();
            chart.setTitle("Selecione um intervalo válido");
            return;
        }

        double dailyGrowthRate;
        try {
            String percentText = percent_fld.getText().replace(",", ".");
            dailyGrowthRate = Double.parseDouble(percentText) / 100.0;
            if (dailyGrowthRate < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            chart.getData().clear();
            chart.setTitle("");
            return;
        }

        NumberAxis xAxis = (NumberAxis) chart.getXAxis();
        NumberAxis yAxis = (NumberAxis) chart.getYAxis();

        xAxis.setLabel("Dias desde o início");
        yAxis.setLabel("Valor do Investimento");

        chart.setTitle("Crescimento do Investimento");

        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        double initialInvestment = 1000.0;

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Investimento");

        for (int day = 0; day <= daysBetween; day++) {
            double value = initialInvestment * Math.pow(1 + dailyGrowthRate, day);
            series.getData().add(new XYChart.Data<>(day, value));
        }

        chart.getData().clear();
        chart.getData().add(series);
    }

}
