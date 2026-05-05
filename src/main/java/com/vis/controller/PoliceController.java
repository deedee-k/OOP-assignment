package com.vis.controller;

import com.vis.model.PoliceReport;
import com.vis.model.Violation;
import com.vis.model.dao.PoliceReportDao;
import com.vis.model.dao.ViolationDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PoliceController {

    @FXML private TableView<PoliceReport> reportTable;
    @FXML private TableView<Violation>    violationTable;
    @FXML private TextField   rVid, rDesc, rOfficer;
    @FXML private DatePicker  rDate;
    @FXML private ComboBox<String> rType;
    @FXML private TextField   vVid, vType, vFine;
    @FXML private DatePicker  vDate;
    @FXML private ComboBox<String> vStatus;
    @FXML private PieChart reportTypeChart;
    @FXML private BarChart<String, Number> violationStatusChart;

    private final PoliceReportDao reportDao    = new PoliceReportDao();
    private final ViolationDao    violationDao = new ViolationDao();

    @FXML
    public void initialize() {
        if (rDate != null)   rDate.setValue(LocalDate.now());
        if (vDate != null)   vDate.setValue(LocalDate.now());
        if (rType != null && rType.getValue() == null) rType.getSelectionModel().selectFirst();
        if (vStatus != null && vStatus.getValue() == null) vStatus.getSelectionModel().selectFirst();
        refreshReports();
        refreshViolations();
    }

    private void refreshReports() {
        try {
            List<PoliceReport> reports = reportDao.findAll();
            reportTable.setItems(FXCollections.observableArrayList(reports));
            updateReportChart(reports);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Reports: " + ex.getMessage()).showAndWait();
        }
    }

    private void refreshViolations() {
        try {
            List<Violation> violations = violationDao.findAll();
            violationTable.setItems(FXCollections.observableArrayList(violations));
            updateViolationChart(violations);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Violations: " + ex.getMessage()).showAndWait();
        }
    }

    private void updateReportChart(List<PoliceReport> reports) {
        if (reportTypeChart == null) return;
        Map<String, Long> byType = reports.stream()
                .filter(r -> r.getReportType() != null)
                .collect(Collectors.groupingBy(PoliceReport::getReportType, Collectors.counting()));
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        byType.forEach((type, count) -> pieData.add(new PieChart.Data(type + " (" + count + ")", count)));
        if (pieData.isEmpty()) pieData.add(new PieChart.Data("No Data", 1));
        reportTypeChart.setData(pieData);
    }

    private void updateViolationChart(List<Violation> violations) {
        if (violationStatusChart == null) return;
        violationStatusChart.getData().clear();
        long paid   = violations.stream().filter(v -> "Paid".equalsIgnoreCase(v.getStatus())).count();
        long unpaid = violations.stream().filter(v -> "Unpaid".equalsIgnoreCase(v.getStatus())).count();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Paid", paid));
        series.getData().add(new XYChart.Data<>("Unpaid", unpaid));
        violationStatusChart.getData().add(series);
    }

    @FXML
    private void onAddReport() {
        try {
            int vid = Integer.parseInt(rVid.getText().trim());
            reportDao.insert(vid, rDate.getValue(), rType.getValue(),
                    rDesc.getText().trim(), rOfficer.getText().trim());
            rVid.clear(); rDesc.clear(); rOfficer.clear();
            refreshReports();
        } catch (NumberFormatException nfe) {
            new Alert(Alert.AlertType.WARNING, "Vehicle ID must be a number.").showAndWait();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add report failed: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onAddViolation() {
        try {
            int vid = Integer.parseInt(vVid.getText().trim());
            double fine = Double.parseDouble(vFine.getText().trim());
            violationDao.insert(vid, vDate.getValue(),
                    vType.getText().trim(), fine, vStatus.getValue());
            vVid.clear(); vType.clear(); vFine.clear();
            refreshViolations();
        } catch (NumberFormatException nfe) {
            new Alert(Alert.AlertType.WARNING, "Vehicle ID and Fine must be numbers.").showAndWait();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add violation failed: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onMarkPaid() {
        Violation sel = violationTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a violation row first.").showAndWait();
            return;
        }
        try {
            violationDao.markPaid(sel.getViolationId());
            refreshViolations();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Update failed: " + ex.getMessage()).showAndWait();
        }
    }
}
