package service;

import dao.BudgetDAO;
import dao.ExpenseDAO;
import model.Expense;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Sits between the UI layer and the DAO layer.
 * The UI never talks to the DAOs directly - it always goes through this
 * service, which is responsible for validating input and applying business
 * rules (e.g. "amount must be positive") before any data touches the database.
 */
public class ExpenseService {

    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final BudgetDAO budgetDAO = new BudgetDAO();

    /** List of valid categories used throughout the UI. */
    public static final String[] CATEGORIES = {
            "Food", "Travel", "Shopping", "Bills", "Education", "Entertainment", "Health", "Other"
    };

    // ---------- Expense CRUD ----------

    public void addExpense(String title, String amountText, String category, String dateText, String description)
            throws IllegalArgumentException, SQLException {
        Expense expense = buildValidatedExpense(0, title, amountText, category, dateText, description);
        expenseDAO.addExpense(expense);
    }

    public void updateExpense(int id, String title, String amountText, String category, String dateText, String description)
            throws IllegalArgumentException, SQLException {
        Expense expense = buildValidatedExpense(id, title, amountText, category, dateText, description);
        expenseDAO.updateExpense(expense);
    }

    public void deleteExpense(int id) throws SQLException {
        expenseDAO.deleteExpense(id);
    }

    public List<Expense> getAllExpenses() throws SQLException {
        return expenseDAO.getAllExpenses();
    }

    public List<Expense> getRecentExpenses(int limit) throws SQLException {
        return expenseDAO.getRecentExpenses(limit);
    }

    public List<Expense> searchByTitle(String keyword) throws SQLException {
        return expenseDAO.searchByTitle(keyword);
    }

    public List<Expense> filterByCategory(String category) throws SQLException {
        return expenseDAO.filterByCategory(category);
    }

    public List<Expense> filterByMonth(int month, int year) throws SQLException {
        return expenseDAO.filterByMonth(month, year);
    }

    // ---------- Summary / totals ----------

    public BigDecimal getTotalExpense() throws SQLException {
        return expenseDAO.getTotalExpense();
    }

    public BigDecimal getCurrentMonthTotal() throws SQLException {
        LocalDate now = LocalDate.now();
        return expenseDAO.getMonthlyTotal(now.getMonthValue(), now.getYear());
    }

    public BigDecimal getMonthlyTotal(int month, int year) throws SQLException {
        return expenseDAO.getMonthlyTotal(month, year);
    }

    public Map<String, BigDecimal> getCategoryWiseTotals(Integer month, Integer year) throws SQLException {
        return expenseDAO.getCategoryWiseTotals(month, year);
    }

    // ---------- Budget ----------

    public void setMonthlyBudget(int month, int year, String amountText) throws IllegalArgumentException, SQLException {
        BigDecimal amount = parsePositiveAmount(amountText);
        budgetDAO.setBudget(month, year, amount);
    }

    public BigDecimal getMonthlyBudget(int month, int year) throws SQLException {
        return budgetDAO.getBudget(month, year);
    }

    public BigDecimal getCurrentMonthBudget() throws SQLException {
        LocalDate now = LocalDate.now();
        return budgetDAO.getBudget(now.getMonthValue(), now.getYear());
    }

    /** Remaining budget = budget - spent so far this month. Can be negative if overspent. */
    public BigDecimal getRemainingBudget(int month, int year) throws SQLException {
        BigDecimal budget = budgetDAO.getBudget(month, year);
        BigDecimal spent = expenseDAO.getMonthlyTotal(month, year);
        return budget.subtract(spent);
    }

    // ---------- CSV export ----------

    /** Writes the given list of expenses to a CSV file at the chosen location. */
    public void exportToCSV(List<Expense> expenses, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("ID,Title,Amount,Category,Date,Description\n");
            for (Expense e : expenses) {
                writer.write(String.format("%d,%s,%s,%s,%s,%s%n",
                        e.getId(),
                        escapeCsv(e.getTitle()),
                        e.getAmount().setScale(2, RoundingMode.HALF_UP),
                        escapeCsv(e.getCategory()),
                        e.getDate(),
                        escapeCsv(e.getDescription() == null ? "" : e.getDescription())));
            }
        }
    }

    /** Wraps a CSV field in quotes if it contains a comma, quote, or newline. */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ---------- Validation helpers ----------

    private Expense buildValidatedExpense(int id, String title, String amountText, String category,
                                           String dateText, String description) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a category.");
        }

        BigDecimal amount = parsePositiveAmount(amountText);
        LocalDate date = parseDate(dateText);

        return new Expense(id, title.trim(), amount, category, date,
                description == null ? "" : description.trim());
    }

    private BigDecimal parsePositiveAmount(String amountText) {
        if (amountText == null || amountText.trim().isEmpty()) {
            throw new IllegalArgumentException("Amount cannot be empty.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Amount must be a valid number.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be a positive number.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate parseDate(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            throw new IllegalArgumentException("Date cannot be empty.");
        }
        try {
            return LocalDate.parse(dateText.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Date must be in yyyy-MM-dd format, e.g. 2026-07-21.");
        }
    }
}
