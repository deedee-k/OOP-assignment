package com.vis.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class CustomerQuery {
    private final IntegerProperty queryId    = new SimpleIntegerProperty();
    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final IntegerProperty vehicleId  = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> queryDate = new SimpleObjectProperty<>();
    private final StringProperty queryText    = new SimpleStringProperty();
    private final StringProperty responseText = new SimpleStringProperty();

    // Resolved display values (populated by DAO via JOIN)
    private final StringProperty customerName = new SimpleStringProperty("");
    private final StringProperty vehicleReg   = new SimpleStringProperty("");

    public CustomerQuery() {}
    public CustomerQuery(int qid, int cid, int vid, LocalDate date, String q, String r) {
        this.queryId.set(qid); this.customerId.set(cid); this.vehicleId.set(vid);
        this.queryDate.set(date); this.queryText.set(q); this.responseText.set(r);
    }

    public int getQueryId()              { return queryId.get(); }
    public int getCustomerId()           { return customerId.get(); }
    public int getVehicleId()            { return vehicleId.get(); }
    public LocalDate getQueryDate()      { return queryDate.get(); }
    public String getQueryText()         { return queryText.get(); }
    public String getResponseText()      { return responseText.get(); }
    public String getCustomerName()      { return customerName.get(); }
    public String getVehicleReg()        { return vehicleReg.get(); }

    public void setCustomerName(String v) { customerName.set(v); }
    public void setVehicleReg(String v)   { vehicleReg.set(v); }

    public IntegerProperty queryIdProperty()    { return queryId; }
    public IntegerProperty customerIdProperty() { return customerId; }
    public IntegerProperty vehicleIdProperty()  { return vehicleId; }
    public ObjectProperty<LocalDate> queryDateProperty() { return queryDate; }
    public StringProperty queryTextProperty()    { return queryText; }
    public StringProperty responseTextProperty() { return responseText; }
    public StringProperty customerNameProperty() { return customerName; }
    public StringProperty vehicleRegProperty()   { return vehicleReg; }
}
