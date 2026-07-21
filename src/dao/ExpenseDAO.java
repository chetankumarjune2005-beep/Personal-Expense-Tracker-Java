package dao;

import model.Expense;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for the "expenses" table.
 * Every method opens its own connection using try-with-resources so that
 * connections/statements/result sets are always closed, even if an exception occurs.
 * All SQL uses PreparedStatement to avoid SQL injection.
 */
public class ExpenseDAO {

    /** Inserts a new expense and returns the auto-generated id. */
    public int addExpense(Expense expense) throws SQLException {
        String sql = "INSERT INTO expenses (title, amount, category, expense_date, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, expense.getTitle());
            ps.setBigDecimal(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setDate(4, java.sql.Date.valueOf(expense.getDate()));
            ps.setString(5, expense.getDescription());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    /** Updates every field of an existing expense, matched by id. */
    public boolean updateExpense(Expense expense) throws SQLException {
        String sql = "UPDATE expenses SET title = ?, amount = ?, category = ?, expense_date = ?, description = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, expense.getTitle());
            ps.setBigDecimal(2, expense.getAmount());
            ps.setString(3, expense.getCategory());
            ps.setDate(4, java.sql.Date.valueOf(expense.getDate()));
            ps.setString(5, expense.getDescription());
            ps.setInt(6, expense.getId());

            return ps.executeUpdate() > 0;
        }
    }

    /** Deletes an expense by id. Returns true if a row was actually deleted. */
    public boolean deleteExpense(int id) throws SQLException {
        String sql = "DELETE FROM expenses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Returns every expense, most recent first. */
    public List<Expense> getAllExpenses() throws SQLException {
        String sql = "SELECT * FROM expenses ORDER BY expense_date DESC, id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapResultSet(rs);
        }
    }

    /** Returns the most recent N expenses, useful for the dashboard's "recent activity" list. */
    public List<Expense> getRecentExpenses(int limit) throws SQLException {
        String sql = "SELECT * FROM expenses ORDER BY expense_date DESC, id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                return mapResultSet(rs);
            }
        }
    }

    /** Case-insensitive search of expenses whose title contains the given keyword. */
    public List<Expense> searchByTitle(String keyword) throws SQLException {
        String sql = "SELECT * FROM expenses WHERE title LIKE ? ORDER BY expense_date DESC, id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return mapResultSet(rs);
            }
        }
    }

    /** Returns all expenses belonging to a single category. */
    public List<Expense> filterByCategory(String category) throws SQLException {
        String sql = "SELECT * FROM expenses WHERE category = ? ORDER BY expense_date DESC, id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                return mapResultSet(rs);
            }
        }
    }

    /** Returns all expenses that fall within the given month/year. */
    public List<Expense> filterByMonth(int month, int year) throws SQLException {
        String sql = "SELECT * FROM expenses WHERE MONTH(expense_date) = ? AND YEAR(expense_date) = ? " +
                     "ORDER BY expense_date DESC, id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                return mapResultSet(rs);
            }
        }
    }

    /** Sum of every expense ever recorded. */
    public BigDecimal getTotalExpense() throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal("total");
            }
        }
        return BigDecimal.ZERO;
    }

    /** Sum of expenses for a specific month/year. */
    public BigDecimal getMonthlyTotal(int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses " +
                     "WHERE MONTH(expense_date) = ? AND YEAR(expense_date) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * Returns a category -> total-spent map.
     * If month and year are both null, totals are calculated across all time.
     * Otherwise totals are restricted to that specific month/year.
     */
    public Map<String, BigDecimal> getCategoryWiseTotals(Integer month, Integer year) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT category, COALESCE(SUM(amount), 0) AS total FROM expenses");
        boolean filterByDate = (month != null && year != null);
        if (filterByDate) {
            sql.append(" WHERE MONTH(expense_date) = ? AND YEAR(expense_date) = ?");
        }
        sql.append(" GROUP BY category ORDER BY total DESC");

        Map<String, BigDecimal> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filterByDate) {
                ps.setInt(1, month);
                ps.setInt(2, year);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("category"), rs.getBigDecimal("total"));
                }
            }
        }
        return result;
    }

    /** Helper that converts a ResultSet of expense rows into a List<Expense>. */
    private List<Expense> mapResultSet(ResultSet rs) throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        while (rs.next()) {
            Expense e = new Expense(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getBigDecimal("amount"),
                    rs.getString("category"),
                    rs.getDate("expense_date").toLocalDate(),
                    rs.getString("description")
            );
            expenses.add(e);
        }
        return expenses;
    }
}
