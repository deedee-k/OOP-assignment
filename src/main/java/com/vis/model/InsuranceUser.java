package com.vis.model;

public class InsuranceUser extends User {
    public InsuranceUser(String userId, String fullName) { super(userId, fullName); }
    @Override public String role()           { return "INSURANCE"; }
    @Override public String dashboardTitle() { return "Insurance — Policies"; }
    @Override public String dashboardFxml()  { return "/com/vis/fxml/InsuranceView.fxml"; }
}
