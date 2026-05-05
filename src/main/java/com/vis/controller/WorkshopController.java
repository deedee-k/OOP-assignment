package com.vis.controller;

import com.vis.model.ServiceRecord;
import com.vis.model.Vehicle;
import com.vis.model.dao.CustomerDao;
import com.vis.model.dao.CustomerDao.CustomerOption;
import com.vis.model.dao.ServiceRecordDao;
import com.vis.model.dao.VehicleDao;
import com.vis.model.dao.VehicleDao.VehicleOption;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class WorkshopController {

    @FXML private TableView<Vehicle>       vehicleTable;
    @FXML private TableView<ServiceRecord> serviceTable;
    @FXML private TextField regField, makeField, modelField, yearField;

    // ComboBoxes replace raw-ID text fields
    @FXML private ComboBox<CustomerOption> ownerCombo;
    @FXML private ComboBox<VehicleOption>  svcVehicleCombo;

    @FXML private TextField  svcType, svcDesc, svcCost;
    @FXML private DatePicker svcDate;
    @FXML private BarChart<String, Number>  makeChart;
    @FXML private LineChart<String, Number> costChart;

    // "Owner Name" column injected in code so it doesn't need a property on Vehicle
    @FXML private TableColumn<Vehicle, String> ownerNameCol;

    private final VehicleDao       vehicleDao  = new VehicleDao();
    private final ServiceRecordDao serviceDao  = new ServiceRecordDao();
    private final CustomerDao      customerDao = new CustomerDao();

    @FXML
    public void initialize() {
        if (svcDate != null) svcDate.setValue(LocalDate.now());
        refreshComboBoxes();
        refreshVehicles();
        refreshServices();
    }

    // ── Combo population ────────────────────────────────────────────────────

    private void refreshComboBoxes() {
        try {
            List<CustomerOption> customers = customerDao.findAllAsOptions();
            ownerCombo.setItems(FXCollections.observableArrayList(customers));

            List<VehicleOption> vehicles = vehicleDao.findAllAsOptions();
            svcVehicleCombo.setItems(FXCollections.observableArrayList(vehicles));
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Loading options: " + ex.getMessage()).showAndWait();
        }
    }

    // ── Vehicle table ────────────────────────────────────────────────────────

    private void refreshVehicles() {
        try {
            // Use the joined query so the table shows owner name instead of raw ID
            List<String[]> rows = vehicleDao.findAllWithOwnerName();

            // Build synthetic Vehicle objects; put the owner name into a parallel list
            // and display via the ownerNameCol callback set in code.
            List<Vehicle> vehicles = rows.stream()
                    .map(r -> new Vehicle(Integer.parseInt(r[0]), r[1], r[2], r[3],
                                          Integer.parseInt(r[4]), 0))
                    .toList();

            // We store owner names so the custom cell factory can read them
            vehicleOwnerNames = rows.stream().map(r -> r[5]).toList();

            vehicleTable.setItems(FXCollections.observableArrayList(vehicles));

            if (ownerNameCol != null) {
                ownerNameCol.setCellValueFactory(cellData -> {
                    int idx = vehicleTable.getItems().indexOf(cellData.getValue());
                    return new javafx.beans.property.SimpleStringProperty(
                            idx >= 0 && idx < vehicleOwnerNames.size() ? vehicleOwnerNames.get(idx) : "");
                });
            }

            updateMakeChart(vehicles);
            refreshComboBoxes(); // keep combos in sync after any add
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Loading vehicles: " + ex.getMessage()).showAndWait();
        }
    }

    private List<String> vehicleOwnerNames = List.of();

    private void refreshServices() {
        try {
            List<ServiceRecord> records = serviceDao.findAll();
            serviceTable.setItems(FXCollections.observableArrayList(records));
            updateCostChart(records);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Loading service records: " + ex.getMessage()).showAndWait();
        }
    }

    private void updateMakeChart(List<Vehicle> vehicles) {
        if (makeChart == null) return;
        makeChart.getData().clear();
        Map<String, Long> byMake = vehicles.stream()
                .filter(v -> v.getMake() != null && !v.getMake().isBlank())
                .collect(Collectors.groupingBy(Vehicle::getMake, Collectors.counting()));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        byMake.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(8)
                .forEach(e -> series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue())));
        makeChart.getData().add(series);
    }

    private void updateCostChart(List<ServiceRecord> records) {
        if (costChart == null) return;
        costChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        AtomicInteger idx = new AtomicInteger(1);
        records.stream().limit(12).forEach(r ->
                series.getData().add(new XYChart.Data<>("#" + idx.getAndIncrement(), r.getCost())));
        costChart.getData().add(series);
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    @FXML
    private void onAddVehicle() {
        try {
            String reg = regField.getText().trim();
            if (reg.isEmpty()) throw new IllegalArgumentException("Registration is required");
            int year = Integer.parseInt(yearField.getText().trim());

            // Resolve owner from combo — 0 means "no owner selected"
            CustomerOption ownerOpt = ownerCombo.getValue();
            int ownerId = ownerOpt != null ? ownerOpt.customerId() : 0;

            vehicleDao.insert(reg, makeField.getText().trim(),
                    modelField.getText().trim(), year, ownerId);
            regField.clear(); makeField.clear(); modelField.clear(); yearField.clear();
            ownerCombo.setValue(null);
            refreshVehicles();
        } catch (NumberFormatException nfe) {
            new Alert(Alert.AlertType.WARNING, "Year must be a number.").showAndWait();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add vehicle failed: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onAddService() {
        try {
            VehicleOption vOpt = svcVehicleCombo.getValue();
            if (vOpt == null) throw new IllegalArgumentException("Please select a vehicle.");
            double cost = Double.parseDouble(svcCost.getText().trim());
            serviceDao.insert(vOpt.vehicleId(), svcDate.getValue(),
                    svcType.getText().trim(), svcDesc.getText().trim(), cost);
            svcVehicleCombo.setValue(null);
            svcType.clear(); svcDesc.clear(); svcCost.clear();
            refreshServices();
        } catch (NumberFormatException nfe) {
            new Alert(Alert.AlertType.WARNING, "Cost must be a number.").showAndWait();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add service failed: " + ex.getMessage()).showAndWait();
        }
    }
}
