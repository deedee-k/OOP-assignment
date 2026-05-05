package com.vis.controller;

import com.vis.model.Insurance;
import com.vis.model.dao.InsuranceDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InsuranceController {

    @FXML private TableView<Insurance> table;
    @FXML private TextField  vid, provider, policy, premium;
    @FXML private DatePicker startDt, endDt;
    @FXML private BarChart<String, Number> providerChart;
    @FXML private PieChart premiumChart;

    private final InsuranceDao dao = new InsuranceDao();

    @FXML
    public void initialize() {
        if (startDt != null) startDt.setValue(LocalDate.now());
        if (endDt   != null) endDt.setValue(LocalDate.now().plusYears(1));
        refresh();
    }

    private void refresh() {
        try {
            List<Insurance> policies = dao.findAll();
            table.setItems(FXCollections.observableArrayList(policies));
            updateCharts(policies);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Insurance: " + ex.getMessage()).showAndWait();
        }
    }

    private void updateCharts(List<Insurance> policies) {
        // Bar chart: policies per provider
        if (providerChart != null) {
            providerChart.getData().clear();
            Map<String, Long> byProvider = policies.stream()
                    .filter(p -> p.getProvider() != null && !p.getProvider().isBlank())
                    .collect(Collectors.groupingBy(Insurance::getProvider, Collectors.counting()));
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            byProvider.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(8)
                    .forEach(e -> series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue())));
            providerChart.getData().add(series);
        }

        // Pie chart: premium ranges
        if (premiumChart != null) {
            long low    = policies.stream().filter(p -> p.getPremium() < 500).count();
            long mid    = policies.stream().filter(p -> p.getPremium() >= 500 && p.getPremium() < 1500).count();
            long high   = policies.stream().filter(p -> p.getPremium() >= 1500).count();
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            if (low  > 0) pieData.add(new PieChart.Data("< $500 (" + low + ")", low));
            if (mid  > 0) pieData.add(new PieChart.Data("$500–$1500 (" + mid + ")", mid));
            if (high > 0) pieData.add(new PieChart.Data("> $1500 (" + high + ")", high));
            if (pieData.isEmpty()) pieData.add(new PieChart.Data("No Data", 1));
            premiumChart.setData(pieData);
        }
    }

    @FXML
    private void onAdd() {
        try {
            int v = Integer.parseInt(vid.getText().trim());
            double pm = Double.parseDouble(premium.getText().trim());
            dao.insert(v, provider.getText().trim(), policy.getText().trim(),
                    startDt.getValue(), endDt.getValue(), pm);
            vid.clear(); provider.clear(); policy.clear(); premium.clear();
            refresh();
        } catch (NumberFormatException nfe) {
            new Alert(Alert.AlertType.WARNING, "Vehicle ID and Premium must be numbers.").showAndWait();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add policy failed: " + ex.getMessage()).showAndWait();
        }
    }
}
