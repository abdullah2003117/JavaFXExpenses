package dao;

import db.Database;
import java.sql.*;

public class SettingsDAO {

    private static final String KEY_BUDGET = "monthly_budget";

    public void setBudget(double budget) {
        String sql = "REPLACE INTO settings(key, value) VALUES(?, ?)";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, KEY_BUDGET);
            pstmt.setString(2, String.valueOf(budget));
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error setting budget: " + e.getMessage());
        }
    }

    public double getBudget() {
        String sql = "SELECT value FROM settings WHERE key = ?";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, KEY_BUDGET);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Double.parseDouble(rs.getString("value"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting budget: " + e.getMessage());
        }
        return 0.0;
    }

    public boolean hasBudget() {
        String sql = "SELECT 1 FROM settings WHERE key = ?";
        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, KEY_BUDGET);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error checking budget existence: " + e.getMessage());
        }
        return false;
    }
}
