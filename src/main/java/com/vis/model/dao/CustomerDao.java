package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {

    public record CustomerOption(int customerId, String label) {
        @Override public String toString() { return label; }
    }

    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customer_id, name, address, phone, email FROM customer ORDER BY customer_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(rs.getInt(1), rs.getString(2),
                        rs.getString(3), rs.getString(4), rs.getString(5)));
            }
        }
        return list;
    }


    public List<CustomerOption> findAllAsOptions() throws SQLException {
        List<CustomerOption> list = new ArrayList<>();
        String sql = "SELECT customer_id, name, phone FROM customer ORDER BY name";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                String phone = rs.getString(3);
                String label = rs.getString(2) +
                               (phone != null && !phone.isBlank() ? " (" + phone + ")" : "");
                list.add(new CustomerOption(rs.getInt(1), label));
            }
        }
        return list;
    }

    public void insert(String name, String address, String phone, String email) throws SQLException {
        String sql = "INSERT INTO customer (name, address, phone, email) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, address);
            ps.setString(3, phone); ps.setString(4, email);
            ps.executeUpdate();
        }
    }

    public void update(int customerId, String name, String address, String phone, String email) throws SQLException {
        String sql = "UPDATE customer SET name = ?, address = ?, phone = ?, email = ? WHERE customer_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, address);
            ps.setString(3, phone); ps.setString(4, email);
            ps.setInt(5, customerId);
            ps.executeUpdate();
        }
    }

    public void delete(int customerId) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }
}
