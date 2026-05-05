package com.vis.model;

import javafx.beans.property.*;

public class Customer {
    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final StringProperty  name       = new SimpleStringProperty();
    private final StringProperty  address    = new SimpleStringProperty();
    private final StringProperty  phone      = new SimpleStringProperty();
    private final StringProperty  email      = new SimpleStringProperty();

    public Customer() {}
    public Customer(int id, String name, String address, String phone, String email) {
        this.customerId.set(id);
        this.name.set(name);
        this.address.set(address);
        this.phone.set(phone);
        this.email.set(email);
    }

    public int getCustomerId()    { return customerId.get(); }
    public String getName()       { return name.get(); }
    public String getAddress()    { return address.get(); }
    public String getPhone()      { return phone.get(); }
    public String getEmail()      { return email.get(); }

    public IntegerProperty customerIdProperty() { return customerId; }
    public StringProperty  nameProperty()       { return name; }
    public StringProperty  addressProperty()    { return address; }
    public StringProperty  phoneProperty()      { return phone; }
    public StringProperty  emailProperty()      { return email; }
}
