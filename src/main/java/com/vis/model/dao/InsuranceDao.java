package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.Insurance;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InsuranceDao {

    public List<Insurance> findAll() throws SQLException {
        List<Insurance> list = new ArrayList<>();
        String sql = "SELECT insurance_id, vehicle_id, provider, policy_number, " +
                     "start_date, end_date, COALESCE(premium,0) FROM insurance ORDER BY insurance_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Insurance(rs.getInt(1), rs.getInt(2),
                        rs.getString(3), rs.getString(4),
                        rs.getDate(5) == null ? null : rs.getDate(5).toLocalDate(),
                        rs.getDate(6) == null ? null : rs.getDate(6).toLocalDate(),
                        rs.getDouble(7)));
            }
        }
        return list;
    }

    public void insert(int vid, String provider, String policy,
                       LocalDate start, LocalDate end, double premium) throws SQLException {
        String sql = "INSERT INTO insurance (vehicle_id, provider, policy_number, " +
                     "start_date, end_date, premium) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vid); ps.setString(2, provider); ps.setString(3, policy);
            ps.setDate(4, Date.valueOf(start)); ps.setDate(5, Date.valueOf(end));
            ps.setDouble(6, premium);
            ps.executeUpdate();
        }
    }
}
