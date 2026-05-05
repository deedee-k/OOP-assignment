package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.ServiceRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServiceRecordDao {

    public List<ServiceRecord> findAll() throws SQLException {
        List<ServiceRecord> list = new ArrayList<>();
        String sql = "SELECT service_id, vehicle_id, service_date, service_type, " +
                     "description, COALESCE(cost,0) FROM service_record ORDER BY service_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ServiceRecord(rs.getInt(1), rs.getInt(2),
                        rs.getDate(3) == null ? null : rs.getDate(3).toLocalDate(),
                        rs.getString(4), rs.getString(5), rs.getDouble(6)));
            }
        }
        return list;
    }

    public void insert(int vid, LocalDate date, String type, String desc, double cost) throws SQLException {
        String sql = "INSERT INTO service_record (vehicle_id, service_date, service_type, description, cost) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, vid); ps.setDate(2, Date.valueOf(date));
            ps.setString(3, type); ps.setString(4, desc); ps.setDouble(5, cost);
            ps.executeUpdate();
        }
    }
}
