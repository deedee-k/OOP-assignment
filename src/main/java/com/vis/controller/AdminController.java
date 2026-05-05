package com.vis.controller;

import com.vis.model.dao.CustomerDao;
import com.vis.model.dao.UserDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AdminController {

    public static class Row {
        private final String userId, fullName, role, active;
        public Row(String[] r) { this.userId=r[0]; this.fullName=r[1]; this.role=r[2]; this.active=r[3]; }
        public String getUserId()   { return userId; }
        public String getFullName() { return fullName; }
        public String getRole()     { return role; }
        public String getActive()   { return active; }
    }

    @FXML private TableView<Row> table;
    @FXML private TextField idField, pwdField, nameField;
    @FXML private ComboBox<String> roleBox;
    @FXML private PieChart roleChart;
    @FXML private BarChart<String, Number> activeChart;

    private final ObservableList<Row> data = FXCollections.observableArrayList();
    private final UserDao dao = new UserDao();
    private final CustomerDao customerDao = new CustomerDao();

    @FXML
    public void initialize() {
        table.setItems(data);
        if (roleBox != null && roleBox.getValue() == null) roleBox.setValue("CUSTOMER");
        refresh();
    }

    private void refresh() {
        try {
            List<Row> rows = dao.findAll().stream().map(Row::new).toList();
            data.setAll(FXCollections.observableArrayList(rows));
            updateCharts(rows);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Users: " + ex.getMessage()).showAndWait();
        }
    }

    private void updateCharts(List<Row> rows) {
        // Pie chart: role distribution
        if (roleChart != null) {
            Map<String, Long> byRole = rows.stream()
                    .collect(Collectors.groupingBy(Row::getRole, Collectors.counting()));
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            byRole.forEach((role, count) -> pieData.add(new PieChart.Data(role + " (" + count + ")", count)));
            roleChart.setData(pieData);
            roleChart.setTitle("");
        }

        // Bar chart: active vs inactive
        if (activeChart != null) {
            activeChart.getData().clear();
            long active = rows.stream().filter(r -> "true".equalsIgnoreCase(r.getActive())).count();
            long inactive = rows.size() - active;
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().add(new XYChart.Data<>("Active", active));
            series.getData().add(new XYChart.Data<>("Inactive", inactive));
            activeChart.getData().add(series);
        }
    }

    @FXML
    private void onAdd() {
        try {
            String id   = idField.getText().trim();
            String pwd  = pwdField.getText().trim();
            String name = nameField.getText().trim();
            String role = roleBox.getValue();
            if (id.isEmpty() || pwd.isEmpty() || role == null)
                throw new IllegalArgumentException("ID, password and role are required.");
            dao.insert(id, pwd, role, name);
            // Also create a matching customer profile so the person appears
            // in the Customers table immediately.
            if ("CUSTOMER".equalsIgnoreCase(role)) {
                customerDao.insert(name, "", "", "");
            }
            idField.clear(); pwdField.clear(); nameField.clear();
            refresh();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add user failed: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML private void onRevoke() { setActive(false); }
    @FXML private void onEnable() { setActive(true); }
    @FXML private void onDelete() {
        Row sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a user first.").showAndWait();
            return;
        }
        javafx.scene.control.ButtonType ok = new javafx.scene.control.ButtonType("Delete",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        javafx.scene.control.ButtonType cancel = new javafx.scene.control.ButtonType("Cancel",
                javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Permanently delete user \"" + sel.getUserId() + "\"? This cannot be undone.",
                ok, cancel);
        confirm.setTitle("Confirm Delete");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ok) {
                try {
                    dao.delete(sel.getUserId());
                    refresh();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Delete failed: " + ex.getMessage()).showAndWait();
                }
            }
        });
    }

    private void setActive(boolean active) {
        Row sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a user first.").showAndWait();
            return;
        }
        try {
            dao.setActive(sel.getUserId(), active);
            refresh();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Update failed: " + ex.getMessage()).showAndWait();
        }
    }
}
