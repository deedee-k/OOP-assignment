package com.vis.model;

import javafx.beans.property.*;

public class Vehicle {
    private final IntegerProperty vehicleId   = new SimpleIntegerProperty();
    private final StringProperty  registration= new SimpleStringProperty();
    private final StringProperty  make        = new SimpleStringProperty();
    private final StringProperty  model       = new SimpleStringProperty();
    private final IntegerProperty year        = new SimpleIntegerProperty();
    private final IntegerProperty ownerId     = new SimpleIntegerProperty();

    public Vehicle() {}
    public Vehicle(int id, String reg, String make, String model, int year, int ownerId) {
        this.vehicleId.set(id);
        this.registration.set(reg);
        this.make.set(make);
        this.model.set(model);
        this.year.set(year);
        this.ownerId.set(ownerId);
    }

    public int getVehicleId()        { return vehicleId.get(); }
    public String getRegistration()  { return registration.get(); }
    public String getMake()          { return make.get(); }
    public String getModel()         { return model.get(); }
    public int getYear()             { return year.get(); }
    public int getOwnerId()          { return ownerId.get(); }

    public IntegerProperty vehicleIdProperty()    { return vehicleId; }
    public StringProperty  registrationProperty() { return registration; }
    public StringProperty  makeProperty()         { return make; }
    public StringProperty  modelProperty()        { return model; }
    public IntegerProperty yearProperty()         { return year; }
    public IntegerProperty ownerIdProperty()      { return ownerId; }
}
