package com.vis.model;

public class PoliceUser extends User {
    public PoliceUser(String userId, String fullName) { super(userId, fullName); }
    @Override public String role()           { return "POLICE"; }
    @Override public String dashboardTitle() { return "Police — Reports & Violations"; }
    @Override public String dashboardFxml()  { return "/com/vis/fxml/PoliceView.fxml"; }
}
