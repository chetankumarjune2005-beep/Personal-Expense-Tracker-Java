package ui;

import model.Expense;
import service.ExpenseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Panel that lists every expense in a JTable and lets the user
 * search, filter, edit, delete and export them.
 */
public class ViewExpensesPanel extends JPanel {

    private final ExpenseService expenseService;
    private final Dashboard dashboard;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JComboBox<String> categoryFilterCombo;
    private JComboBox<String> monthFilterCombo;

    private static final String ALL_CATEGORIES = "All Categories";
    private static final String ALL_MONTHS = "All Months";

    public ViewExpensesPanel(ExpenseService expenseService, Dashboard dashboard) {
        this.expenseService = expenseService;
        this.dashboard = dashboard;
        buildUI();
        loadAllExpenses();
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JLabel heading = new JLabel("All Expenses");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        // ---- Filter bar ----
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filterPanel.setBackground(Color.WHITE);

        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> handleSearch());

        categoryFilterCombo = new JComboBox<>();
        categoryFilterCombo.addItem(ALL_CATEGORIES);
        for (String category : ExpenseService.CATEGORIES) {
            categoryFilterCombo.addItem(category);
        }
        categoryFilterCombo.addActionListener(e -> handleFilter());

        monthFilterCombo = new JComboBox<>();
        monthFilterCombo.addItem(ALL_MONTHS);
        populateLastMonths(monthFilterCombo, 12);
        monthFilterCombo.addActionListener(e -> handleFilter());

        JButton clearButton = new JButton("Clear Filters");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            categoryFilterCombo.setSelectedIndex(0);
            monthFilterCombo.setSelectedIndex(0);
            loadAllExpenses();
        });

        filterPanel.add(new JLabel("Search title:"));
        filterPanel.add(searchField);
        filterPanel.add(searchButton);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilterCombo);
        filterPanel.add(new JLabel("Month:"));
        filterPanel.add(monthFilterCombo);
        filterPanel.add(clearButton);

        add(filterPanel, BorderLayout.PAGE_START);

        // ---- Table ----
        String[] columns = {"ID", "Title", "Amount", "Category", "Date", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ---- Action buttons ----
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.setBackground(Color.WHITE);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> handleEdit());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setBackground(new Color(198, 40, 40));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(e -> handleDelete());

        JButton exportButton = new JButton("Export to CSV");
        exportButton.addActionListener(e -> handleExport());

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(exportButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /** Adds the current month plus the previous `count - 1` months to the given combo box. */
    private void populateLastMonths(JComboBox<String> combo, int count) {
        YearMonth current = YearMonth.now();
        for (int i = 0; i < count; i++) {
            YearMonth ym = current.minusMonths(i);
            String label = ym.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + ym.getYear();
            combo.addItem(label);
        }
    }

    // ---------- Data loading ----------

    public void loadAllExpenses() {
        try {
            populateTable(expenseService.getAllExpenses());
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadAllExpenses();
            return;
        }
        try {
            populateTable(expenseService.searchByTitle(keyword));
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void handleFilter() {
        String selectedCategory = (String) categoryFilterCombo.getSelectedItem();
        String selectedMonth = (String) monthFilterCombo.getSelectedItem();

        try {
            if (selectedMonth != null && !selectedMonth.equals(ALL_MONTHS)) {
                YearMonth ym = parseMonthLabel(selectedMonth);
                List<Expense> monthResults = expenseService.filterByMonth(ym.getMonthValue(), ym.getYear());
                if (selectedCategory != null && !selectedCategory.equals(ALL_CATEGORIES)) {
                    monthResults.removeIf(exp -> !exp.getCategory().equals(selectedCategory));
                }
                populateTable(monthResults);
            } else if (selectedCategory != null && !selectedCategory.equals(ALL_CATEGORIES)) {
                populateTable(expenseService.filterByCategory(selectedCategory));
            } else {
                loadAllExpenses();
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private YearMonth parseMonthLabel(String label) {
        // label format: "July 2026"
        String[] parts = label.split(" ");
        String monthName = parts[0];
        int year = Integer.parseInt(parts[1]);
        int monthValue = java.time.Month.valueOf(monthName.toUpperCase(Locale.ENGLISH)).getValue();
        return YearMonth.of(year, monthValue);
    }

    private void populateTable(List<Expense> expenses) {
        tableModel.setRowCount(0);
        for (Expense e : expenses) {
            tableModel.addRow(new Object[]{
                    e.getId(),
                    e.getTitle(),
                    "Rs. " + e.getAmount().setScale(2, RoundingMode.HALF_UP),
                    e.getCategory(),
                    e.getDate().toString(),
                    e.getDescription()
            });
        }
    }

    // ---------- Edit ----------

    private void handleEdit() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);
        String amountDisplay = ((String) tableModel.getValueAt(selectedRow, 2)).replace("Rs. ", "");
        String category = (String) tableModel.getValueAt(selectedRow, 3);
        String date = (String) tableModel.getValueAt(selectedRow, 4);
        String description = (String) tableModel.getValueAt(selectedRow, 5);

        showEditDialog(id, title, amountDisplay, category, date, description);
    }

    private void showEditDialog(int id, String title, String amount, String category, String date, String description) {
        JTextField titleField = new JTextField(title, 18);
        JTextField amountField = new JTextField(amount, 18);
        JComboBox<String> categoryCombo = new JComboBox<>(ExpenseService.CATEGORIES);
        categoryCombo.setSelectedItem(category);
        JTextField dateField = new JTextField(date, 18);
        JTextArea descArea = new JTextArea(description, 4, 18);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Amount (Rs.):"));
        panel.add(amountField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("Date (yyyy-MM-dd):"));
        panel.add(dateField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descArea));

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Expense",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                expenseService.updateExpense(
                        id,
                        titleField.getText(),
                        amountField.getText(),
                        (String) categoryCombo.getSelectedItem(),
                        dateField.getText(),
                        descArea.getText()
                );
                JOptionPane.showMessageDialog(this, "Expense updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllExpenses();
                dashboard.refreshAll();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                showDbError(ex);
            }
        }
    }

    // ---------- Delete ----------

    private void handleDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String title = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete \"" + title + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                expenseService.deleteExpense(id);
                JOptionPane.showMessageDialog(this, "Expense deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllExpenses();
                dashboard.refreshAll();
            } catch (SQLException ex) {
                showDbError(ex);
            }
        }
    }

    // ---------- Export ----------

    private void handleExport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("expenses_" + LocalDate.now() + ".csv"));
        int userChoice = fileChooser.showSaveDialog(this);

        if (userChoice == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                List<Expense> expenses = expenseService.getAllExpenses();
                expenseService.exportToCSV(expenses, file);
                JOptionPane.showMessageDialog(this, "Exported " + expenses.size() + " expenses to:\n" + file.getAbsolutePath(),
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                showDbError(ex);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to write CSV file: " + ex.getMessage(),
                        "Export Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
