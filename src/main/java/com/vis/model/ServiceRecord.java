package com.vis.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class ServiceRecord {
    private final IntegerProperty serviceId   = new SimpleIntegerProperty();
    private final IntegerProperty vehicleId   = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> serviceDate = new SimpleObjectProperty<>();
    private final StringProperty  serviceType = new SimpleStringProperty();
    private final StringProperty  description = new SimpleStringProperty();
    private final DoubleProperty  cost        = new SimpleDoubleProperty();

    public ServiceRecord() {}
    public ServiceRecord(int sid, int vid, LocalDate date, String type, String desc, double cost) {
        this.serviceId.set(sid);
        this.vehicleId.set(vid);
        this.serviceDate.set(date);
        this.serviceType.set(type);
        this.description.set(desc);
        this.cost.set(cost);
    }

    public int getServiceId()           { return serviceId.get(); }
    public int getVehicleId()           { return vehicleId.get(); }
    public LocalDate getServiceDate()   { return serviceDate.get(); }
    public String getServiceType()      { return serviceType.get(); }
    public String getDescription()      { return description.get(); }
    public double getCost()             { return cost.get(); }

    public IntegerProperty serviceIdProperty()   { return serviceId; }
    public IntegerProperty vehicleIdProperty()   { return vehicleId; }
    public ObjectProperty<LocalDate> serviceDateProperty() { return serviceDate; }
    public StringProperty  serviceTypeProperty() { return serviceType; }
    public StringProperty  descriptionProperty() { return description; }
    public DoubleProperty  costProperty()        { return cost; }
}
