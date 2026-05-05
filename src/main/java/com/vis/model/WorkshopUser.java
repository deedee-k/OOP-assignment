package com.vis.model;

public class WorkshopUser extends User {
    public WorkshopUser(String userId, String fullName) { super(userId, fullName); }
    @Override public String role()           { return "WORKSHOP"; }
    @Override public String dashboardTitle() { return "Workshop — Vehicles & Service Records"; }
    @Override public String dashboardFxml()  { return "/com/vis/fxml/WorkshopView.fxml"; }
}
