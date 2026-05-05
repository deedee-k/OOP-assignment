package com.vis.model;

public class CustomerUser extends User {
    public CustomerUser(String userId, String fullName) { super(userId, fullName); }
    @Override public String role()           { return "CUSTOMER"; }
    @Override public String dashboardTitle() { return "Customer — Vehicle Info & Queries"; }
    @Override public String dashboardFxml()  { return "/com/vis/fxml/CustomerView.fxml"; }
}
