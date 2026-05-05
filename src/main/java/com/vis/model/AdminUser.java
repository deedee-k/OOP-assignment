package com.vis.model;

public class AdminUser extends User {
    public AdminUser(String userId, String fullName) { super(userId, fullName); }
    @Override public String role()           { return "ADMIN"; }
    @Override public String dashboardTitle() { return "Admin — All Portals"; }
    @Override public String dashboardFxml()  { return "/com/vis/fxml/AdminShellView.fxml"; }
}
