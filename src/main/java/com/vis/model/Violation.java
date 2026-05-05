package com.vis.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Violation {
    private final IntegerProperty violationId  = new SimpleIntegerProperty();
    private final IntegerProperty vehicleId    = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> violationDate = new SimpleObjectProperty<>();
    private final StringProperty violationType = new SimpleStringProperty();
    private final DoubleProperty fineAmount    = new SimpleDoubleProperty();
    private final StringProperty status        = new SimpleStringProperty();

    public Violation() {}
    public Violation(int id, int vid, LocalDate date, String type, double fine, String status) {
        this.violationId.set(id); this.vehicleId.set(vid); this.violationDate.set(date);
        this.violationType.set(type); this.fineAmount.set(fine); this.status.set(status);
    }

    public int getViolationId()           { return violationId.get(); }
    public int getVehicleId()             { return vehicleId.get(); }
    public LocalDate getViolationDate()   { return violationDate.get(); }
    public String getViolationType()      { return violationType.get(); }
    public double getFineAmount()         { return fineAmount.get(); }
    public String getStatus()             { return status.get(); }

    public IntegerProperty violationIdProperty()  { return violationId; }
    public IntegerProperty vehicleIdProperty()    { return vehicleId; }
    public ObjectProperty<LocalDate> violationDateProperty() { return violationDate; }
    public StringProperty violationTypeProperty() { return violationType; }
    public DoubleProperty fineAmountProperty()    { return fineAmount; }
    public StringProperty statusProperty()        { return status; }
}
