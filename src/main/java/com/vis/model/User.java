package com.vis.model;


public abstract class User {

    protected final String userId;
    protected final String fullName;

    protected User(String userId, String fullName) {
        this.userId = userId;
        this.fullName = fullName;
    }

    public String getUserId()   { return userId; }
    public String getFullName() { return fullName; }

    public abstract String role();

    public abstract String dashboardTitle();


    public abstract String dashboardFxml();

    public static User of(String userId, String fullName, String roleName) {
        switch (roleName == null ? "" : roleName.toUpperCase()) {
            case "ADMIN":     return new AdminUser(userId, fullName);
            case "WORKSHOP":  return new WorkshopUser(userId, fullName);
            case "CUSTOMER":  return new CustomerUser(userId, fullName);
            case "POLICE":    return new PoliceUser(userId, fullName);
            case "INSURANCE": return new InsuranceUser(userId, fullName);
            default: throw new IllegalArgumentException("Unknown role: " + roleName);
        }
    }

    @Override
    public String toString() { return role() + ":" + userId; }
}
