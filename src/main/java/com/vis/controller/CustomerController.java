package com.vis.controller;

import com.vis.model.Customer;
import com.vis.model.CustomerQuery;
import com.vis.model.dao.CustomerDao;
import com.vis.model.dao.CustomerDao.CustomerOption;
import com.vis.model.dao.CustomerQueryDao;
import com.vis.model.dao.VehicleDao;
import com.vis.model.dao.VehicleDao.VehicleOption;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

public class CustomerController {

    private static final int PAGE_SIZE = 5;

    // ── Customer table
    @FXML private TableView<Customer> customerTable;

    // ── Add-customer form
    @FXML private TextField addNameField, addAddressField, addPhoneField, addEmailField;

    // ── Edit/delete form (populated when a row is selected)
    @FXML private TextField editNameField, editAddressField, editPhoneField, editEmailField;

    // ── Vehicle catalog scroll
    @FXML private VBox customerListBox;

    // ── Query table + pagination
    @FXML private TableView<CustomerQuery> queryTable;
    @FXML private Pagination pagination;

    // ── Submit-query form (dropdowns)
    @FXML private ComboBox<CustomerOption> queryCustCombo;
    @FXML private ComboBox<VehicleOption>  queryVehicleCombo;
    @FXML private TextField queryField, responseField;

    private final CustomerDao      customerDao = new CustomerDao();
    private final VehicleDao       vehicleDao  = new VehicleDao();
    private final CustomerQueryDao queryDao    = new CustomerQueryDao();
    private List<CustomerQuery>    queries     = List.of();

    @FXML
    public void initialize() {
        loadCustomers();
        loadVehicleScroll();
        loadQueries();
        refreshQueryCombos();

        // When a row is selected, populate the edit form
        customerTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        editNameField.setText(newSel.getName());
                        editAddressField.setText(newSel.getAddress());
                        editPhoneField.setText(newSel.getPhone());
                        editEmailField.setText(newSel.getEmail());
                    }
                });
    }

    // ── Data loaders ─────────────────────────────────────────────────────────

    private void loadCustomers() {
        try {
            customerTable.setItems(FXCollections.observableArrayList(customerDao.findAll()));
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Customers: " + ex.getMessage()).showAndWait();
        }
    }

    private void loadVehicleScroll() {
        try {
            List<String[]> rows = vehicleDao.findAllWithOwnerName();
            customerListBox.getChildren().clear();
            for (int i = 0; i < rows.size(); i++) {
                String[] r = rows.get(i);
                // r = [vehicle_id, registration, make, model, year, owner_name]
                Label row = new Label(String.format("%d.  %-14s  %s %s  (%s)  —  Owner: %s",
                        i + 1, r[1], r[2], r[3], r[4], r[5]));
                row.setStyle("-fx-padding: 5 10; -fx-font-size: 12px; -fx-text-fill: #0f172a;");
                customerListBox.getChildren().add(row);

                // subtle alternating background
                if (i % 2 == 0) {
                    row.setStyle(row.getStyle() + " -fx-background-color: #f8fafc;");
                }
            }
            if (rows.isEmpty()) {
                Label empty = new Label("No vehicles registered yet.");
                empty.setStyle("-fx-padding: 10; -fx-text-fill: #94a3b8;");
                customerListBox.getChildren().add(empty);
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Vehicles: " + ex.getMessage()).showAndWait();
        }
    }

    private void loadQueries() {
        try {
            queries = queryDao.findAll();
            int pageCount = Math.max(1, (int) Math.ceil(queries.size() / (double) PAGE_SIZE));
            pagination.setPageCount(pageCount);
            pagination.setCurrentPageIndex(0);
            pagination.setPageFactory(pageIndex -> {
                int from = pageIndex * PAGE_SIZE;
                int to   = Math.min(from + PAGE_SIZE, queries.size());
                queryTable.setItems(FXCollections.observableArrayList(queries.subList(from, to)));
                return new VBox(); // Pagination requires a non-null node; table lives outside it
            });
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Queries: " + ex.getMessage()).showAndWait();
        }
    }

    private void refreshQueryCombos() {
        try {
            queryCustCombo.setItems(FXCollections.observableArrayList(customerDao.findAllAsOptions()));
            queryVehicleCombo.setItems(FXCollections.observableArrayList(vehicleDao.findAllAsOptions()));
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Loading combos: " + ex.getMessage()).showAndWait();
        }
    }

    // ── Add customer ──────────────────────────────────────────────────────────

    @FXML
    private void onAddCustomer() {
        String name = addNameField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Name is required.").showAndWait();
            return;
        }
        try {
            customerDao.insert(
                    name,
                    addAddressField.getText().trim(),
                    addPhoneField.getText().trim(),
                    addEmailField.getText().trim());
            addNameField.clear(); addAddressField.clear();
            addPhoneField.clear(); addEmailField.clear();
            loadCustomers();
            refreshQueryCombos();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Add failed: " + ex.getMessage()).showAndWait();
        }
    }


    @FXML
    private void onEditCustomer() {
        Customer sel = customerTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a customer row first.").showAndWait();
            return;
        }
        String name = editNameField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Name is required.").showAndWait();
            return;
        }
        try {
            customerDao.update(sel.getCustomerId(), name,
                    editAddressField.getText().trim(),
                    editPhoneField.getText().trim(),
                    editEmailField.getText().trim());
            clearEditFields();
            loadCustomers();
            refreshQueryCombos();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Update failed: " + ex.getMessage()).showAndWait();
        }
    }

    // ── Delete customer ───────────────────────────────────────────────────────

    @FXML
    private void onDeleteCustomer() {
        Customer sel = customerTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a customer row first.").showAndWait();
            return;
        }
        ButtonType ok     = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Permanently delete \"" + sel.getName() + "\"? This cannot be undone.",
                ok, cancel);
        confirm.setTitle("Confirm Delete");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ok) {
                try {
                    customerDao.delete(sel.getCustomerId());
                    clearEditFields();
                    loadCustomers();
                    refreshQueryCombos();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Delete failed: " + ex.getMessage()).showAndWait();
                }
            }
        });
    }

    // ── Submit query ──────────────────────────────────────────────────────────

    @FXML
    private void onAddQuery() {
        CustomerOption cOpt = queryCustCombo.getValue();
        VehicleOption  vOpt = queryVehicleCombo.getValue();
        if (cOpt == null || vOpt == null) {
            new Alert(Alert.AlertType.WARNING, "Please select both a customer and a vehicle.").showAndWait();
            return;
        }
        try {
            queryDao.insert(cOpt.customerId(), vOpt.vehicleId(),
                    LocalDate.now(), queryField.getText().trim(), responseField.getText().trim());
            queryCustCombo.setValue(null);
            queryVehicleCombo.setValue(null);
            queryField.clear();
            responseField.clear();
            loadQueries();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Submit query failed: " + ex.getMessage()).showAndWait();
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void clearEditFields() {
        editNameField.clear(); editAddressField.clear();
        editPhoneField.clear(); editEmailField.clear();
    }
}
