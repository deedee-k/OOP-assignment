package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.PoliceReport;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PoliceReportDao {

    public List<PoliceReport> findAll() throws SQLException {
        List<PoliceReport> list = new ArrayList<>();
        String sql = "SELECT report_id, vehicle_id, report_date, report_type, " +
                     "description, officer_name FROM police_report ORDER BY report_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new PoliceReport(rs.getInt(1), rs.getInt(2),
                        rs.getDate(3) == null ? null : rs.getDate(3).toLocalDate(),
                        rs.getString(4), rs.getString(5), rs.getString(6)));
            }
        }
        return list;
    }

    public void insert(int vid, LocalDate date, String type, String desc, String officer) throws SQLException {
        String sql = "INSERT INTO police_report (vehicle_id, report_date, report_type, " +
                     "description, officer_name) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vid); ps.setDate(2, Date.valueOf(date));
            ps.setString(3, type); ps.setString(4, desc); ps.setString(5, officer);
            ps.executeUpdate();
        }
    }
}
