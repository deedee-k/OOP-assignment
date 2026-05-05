package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.Violation;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ViolationDao {

    public List<Violation> findAll() throws SQLException {
        List<Violation> list = new ArrayList<>();
        String sql = "SELECT violation_id, vehicle_id, violation_date, violation_type, " +
                     "COALESCE(fine_amount,0), status FROM violation ORDER BY violation_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Violation(rs.getInt(1), rs.getInt(2),
                        rs.getDate(3) == null ? null : rs.getDate(3).toLocalDate(),
                        rs.getString(4), rs.getDouble(5), rs.getString(6)));
            }
        }
        return list;
    }

    public void insert(int vid, LocalDate date, String type, double fine, String status) throws SQLException {
        String sql = "INSERT INTO violation (vehicle_id, violation_date, violation_type, " +
                     "fine_amount, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vid); ps.setDate(2, Date.valueOf(date));
            ps.setString(3, type); ps.setDouble(4, fine); ps.setString(5, status);
            ps.executeUpdate();
        }
    }

    public void markPaid(int violationId) throws SQLException {
        String sql = "UPDATE violation SET status = 'Paid' WHERE violation_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, violationId);
            ps.executeUpdate();
        }
    }
}
