package com.vis.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class PoliceReport {
    private final IntegerProperty reportId   = new SimpleIntegerProperty();
    private final IntegerProperty vehicleId  = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> reportDate = new SimpleObjectProperty<>();
    private final StringProperty reportType  = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final StringProperty officerName = new SimpleStringProperty();

    public PoliceReport() {}
    public PoliceReport(int rid, int vid, LocalDate date, String type, String desc, String officer) {
        this.reportId.set(rid); this.vehicleId.set(vid); this.reportDate.set(date);
        this.reportType.set(type); this.description.set(desc); this.officerName.set(officer);
    }

    public int getReportId()             { return reportId.get(); }
    public int getVehicleId()            { return vehicleId.get(); }
    public LocalDate getReportDate()     { return reportDate.get(); }
    public String getReportType()        { return reportType.get(); }
    public String getDescription()       { return description.get(); }
    public String getOfficerName()       { return officerName.get(); }

    public IntegerProperty reportIdProperty()    { return reportId; }
    public IntegerProperty vehicleIdProperty()   { return vehicleId; }
    public ObjectProperty<LocalDate> reportDateProperty() { return reportDate; }
    public StringProperty reportTypeProperty()   { return reportType; }
    public StringProperty descriptionProperty()  { return description; }
    public StringProperty officerNameProperty()  { return officerName; }
}
