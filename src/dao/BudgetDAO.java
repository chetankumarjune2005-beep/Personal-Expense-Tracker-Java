package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for the "budgets" table.
 * There is at most one budget row per (month, year) pair, enforced by a
 * UNIQUE constraint in the database, so "setting" a budget is really an
 * insert-or-update (UPSERT) operation.
 */
public class BudgetDAO {

    /** Creates or overwrites the budget for the given month/year. */
    public void setBudget(int month, int year, BigDecimal amount) throws SQLException {
        String sql = "INSERT INTO budgets (month, year, amount) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE amount = VALUES(amount)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            ps.setBigDecimal(3, amount);
            ps.executeUpdate();
        }
    }

    /** Returns the budget for a given month/year, or BigDecimal.ZERO if none has been set. */
    public BigDecimal getBudget(int month, int year) throws SQLException {
        String sql = "SELECT amount FROM budgets WHERE month = ? AND year = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("amount");
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
