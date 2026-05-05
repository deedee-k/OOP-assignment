package com.vis.model.dao;

import com.vis.db.Database;
import com.vis.model.Vehicle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDao {

    public record VehicleOption(int vehicleId, String label) {
        @Override public String toString() { return label; }
    }

    public List<Vehicle> findAll() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT vehicle_id, registration_number, make, model, year, " +
                     "COALESCE(owner_id, 0) FROM vehicle ORDER BY vehicle_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Vehicle(rs.getInt(1), rs.getString(2),
                        rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getInt(6)));
            }
        }
        return list;
    }

    /**
     * Returns vehicles with the owner's name resolved from the customer table.
     * The ownerName column is appended to the label but the Vehicle object still
     * carries ownerId so existing code is unaffected.
     */
    public List<String[]> findAllWithOwnerName() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT v.vehicle_id, v.registration_number, v.make, v.model, v.year, " +
                     "COALESCE(c.name, 'Unassigned') AS owner_name " +
                     "FROM vehicle v LEFT JOIN customer c ON v.owner_id = c.customer_id " +
                     "ORDER BY v.vehicle_id";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6)
                });
            }
        }
        return list;
    }

    /** Returns options suitable for a ComboBox: label = "REG — Make Model (Year)". */
    public List<VehicleOption> findAllAsOptions() throws SQLException {
        List<VehicleOption> list = new ArrayList<>();
        String sql = "SELECT vehicle_id, registration_number, make, model, year " +
                     "FROM vehicle ORDER BY registration_number";
        try (Connection c = Database.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                String label = rs.getString(2) + " — " + rs.getString(3) +
                               " " + rs.getString(4) + " (" + rs.getInt(5) + ")";
                list.add(new VehicleOption(rs.getInt(1), label));
            }
        }
        return list;
    }

    public void insert(String reg, String make, String model, int year, int ownerId) throws SQLException {
        String sql = "INSERT INTO vehicle (registration_number, make, model, year, owner_id) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reg); ps.setString(2, make); ps.setString(3, model);
            ps.setInt(4, year);
            if (ownerId > 0) ps.setInt(5, ownerId); else ps.setNull(5, Types.INTEGER);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM vehicle WHERE vehicle_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
