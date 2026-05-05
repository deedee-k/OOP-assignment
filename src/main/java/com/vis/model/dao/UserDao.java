package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    public User authenticate(String userId, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, role FROM app_user " +
                     "WHERE user_id = ? AND password = ? AND active = TRUE";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return User.of(rs.getString("user_id"),
                                   rs.getString("full_name"),
                                   rs.getString("role"));
                }
            }
        }
        return null;
    }

    public List<String[]> findAll() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, role, active FROM app_user ORDER BY user_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[] {
                    rs.getString(1), rs.getString(2),
                    rs.getString(3), String.valueOf(rs.getBoolean(4))
                });
            }
        }
        return list;
    }

    public void insert(String id, String pwd, String role, String fullName) throws SQLException {
        String sql = "INSERT INTO app_user (user_id, password, role, full_name, active) " +
                     "VALUES (?, ?, ?, ?, TRUE)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, pwd);
            ps.setString(3, role); ps.setString(4, fullName);
            ps.executeUpdate();
        }
    }

    /** True if a user with the given ID already exists (any active state). */
    public boolean exists(String userId) throws SQLException {
        String sql = "SELECT 1 FROM app_user WHERE user_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void setActive(String userId, boolean active) throws SQLException {
        String sql = "UPDATE app_user SET active = ? WHERE user_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, active); ps.setString(2, userId);
            ps.executeUpdate();
        }
    }

    public void delete(String userId) throws SQLException {
        String sql = "DELETE FROM app_user WHERE user_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
        }
    }
}
