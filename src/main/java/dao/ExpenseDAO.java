package dao;

import db.Database;
import model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    public void insertExpense(Expense e) {
        String sql = "INSERT INTO expenses(category, amount, date, description) VALUES(?, ?, ?, ?)";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, e.getCategory());
            pstmt.setDouble(2, e.getAmount());
            pstmt.setString(3, e.getDate());
            pstmt.setString(4, e.getNote());
            pstmt.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Error inserting expense: " + ex.getMessage());
        }
    }

    public void updateExpense(Expense e) {
        String sql = "UPDATE expenses SET category = ?, amount = ?, date = ?, description = ? WHERE id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, e.getCategory());
            pstmt.setDouble(2, e.getAmount());
            pstmt.setString(3, e.getDate());
            pstmt.setString(4, e.getNote());
            pstmt.setInt(5, e.getId());
            pstmt.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Error updating expense: " + ex.getMessage());
        }
    }

    public void deleteExpense(int id) {
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Error deleting expense: " + ex.getMessage());
        }
    }

    public List<Expense> getAllExpenses() {
        String sql = "SELECT * FROM expenses";
        List<Expense> list = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToExpense(rs));
            }
        } catch (SQLException ex) {
            System.err.println("Error getting all expenses: " + ex.getMessage());
        }
        return list;
    }

    public List<Expense> getExpensesByMonth(String yyyyMM) {
        // Assumes yyyyMM format, e.g. 202311. Converts to 2023-11 for LIKE query.
        String year = yyyyMM.substring(0, 4);
        String month = yyyyMM.substring(4);
        String searchPattern = year + "-" + month + "%";

        String sql = "SELECT * FROM expenses WHERE date LIKE ?";
        List<Expense> list = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, searchPattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error getting expenses by month: " + ex.getMessage());
        }
        return list;
    }

    public List<Expense> getExpensesByDateRange(String start, String end) {
        String sql = "SELECT * FROM expenses WHERE date BETWEEN ? AND ?";
        List<Expense> list = new ArrayList<>();

        try (Connection conn = Database.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, start);
            pstmt.setString(2, end);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error getting expenses by date range: " + ex.getMessage());
        }
        return list;
    }

    private Expense mapResultSetToExpense(ResultSet rs) throws SQLException {
        return new Expense(
                rs.getInt("id"),
                rs.getString("category"),
                rs.getDouble("amount"),
                rs.getString("date"),
                rs.getString("description")
        );
    }
}
