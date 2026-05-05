package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.CustomerQuery;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerQueryDao {

    public List<CustomerQuery> findAll() throws SQLException {
        List<CustomerQuery> list = new ArrayList<>();
        String sql =
            "SELECT q.query_id, q.customer_id, q.vehicle_id, q.query_date, " +
            "       q.query_text, q.response_text, " +
            "       COALESCE(c.name, 'Unknown') AS customer_name, " +
            "       COALESCE(v.registration_number, 'Unknown') AS vehicle_reg " +
            "FROM customer_query q " +
            "LEFT JOIN customer c ON q.customer_id = c.customer_id " +
            "LEFT JOIN vehicle  v ON q.vehicle_id  = v.vehicle_id " +
            "ORDER BY q.query_id DESC";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                CustomerQuery cq = new CustomerQuery(
                        rs.getInt(1), rs.getInt(2), rs.getInt(3),
                        rs.getDate(4) == null ? null : rs.getDate(4).toLocalDate(),
                        rs.getString(5), rs.getString(6));
                // Attach the resolved display names
                cq.setCustomerName(rs.getString(7));
                cq.setVehicleReg(rs.getString(8));
                list.add(cq);
            }
        }
        return list;
    }

    public void insert(int cid, int vid, LocalDate date, String q, String r) throws SQLException {
        String sql = "INSERT INTO customer_query (customer_id, vehicle_id, query_date, " +
                     "query_text, response_text) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, cid); ps.setInt(2, vid);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, q); ps.setString(5, r);
            ps.executeUpdate();
        }
    }
}
