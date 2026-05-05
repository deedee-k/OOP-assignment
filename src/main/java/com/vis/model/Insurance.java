package com.vis.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Insurance {
    private final IntegerProperty insuranceId = new SimpleIntegerProperty();
    private final IntegerProperty vehicleId   = new SimpleIntegerProperty();
    private final StringProperty  provider    = new SimpleStringProperty();
    private final StringProperty  policyNumber= new SimpleStringProperty();
    private final ObjectProperty<LocalDate> startDate = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> endDate   = new SimpleObjectProperty<>();
    private final DoubleProperty  premium     = new SimpleDoubleProperty();

    public Insurance() {}
    public Insurance(int id, int vid, String provider, String policy,
                     LocalDate start, LocalDate end, double premium) {
        this.insuranceId.set(id); this.vehicleId.set(vid);
        this.provider.set(provider); this.policyNumber.set(policy);
        this.startDate.set(start); this.endDate.set(end); this.premium.set(premium);
    }

    public int getInsuranceId()       { return insuranceId.get(); }
    public int getVehicleId()         { return vehicleId.get(); }
    public String getProvider()       { return provider.get(); }
    public String getPolicyNumber()   { return policyNumber.get(); }
    public LocalDate getStartDate()   { return startDate.get(); }
    public LocalDate getEndDate()     { return endDate.get(); }
    public double getPremium()        { return premium.get(); }

    public IntegerProperty insuranceIdProperty() { return insuranceId; }
    public IntegerProperty vehicleIdProperty()   { return vehicleId; }
    public StringProperty  providerProperty()    { return provider; }
    public StringProperty  policyNumberProperty(){ return policyNumber; }
    public ObjectProperty<LocalDate> startDateProperty() { return startDate; }
    public ObjectProperty<LocalDate> endDateProperty()   { return endDate; }
    public DoubleProperty  premiumProperty()     { return premium; }
}
