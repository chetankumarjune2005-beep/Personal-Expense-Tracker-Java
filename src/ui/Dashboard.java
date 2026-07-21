package ui;

import model.Expense;
import service.ExpenseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main application window. Hosts a JTabbedPane with:
 *   1. Overview  - totals, budget summary, recent expenses, category chart
 *   2. Add Expense
 *   3. View Expenses (search/filter/edit/delete/export)
 *   4. Budget management
 *
 * refreshAll() is called by the other panels whenever data changes, so the
 * Overview tab always reflects the latest numbers.
 */
public class Dashboard extends JFrame {

    private final ExpenseService expenseService = new ExpenseService();

    private JLabel totalExpenseLabel;
    private JLabel monthTotalLabel;
    private JLabel budgetLabel;
    private JLabel remainingBudgetLabel;
    private JLabel budgetWarningLabel;

    private DefaultTableModel recentTableModel;
    private CategoryChartPanel chartPanel;

    private ViewExpensesPanel viewExpensesPanel;
    private BudgetPanel budgetPanel;

    public Dashboard() {
        setTitle("Personal Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 550));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel overviewPanel = buildOverviewPanel();
        AddExpenseForm addExpenseForm = new AddExpenseForm(expenseService, this);
        viewExpensesPanel = new ViewExpensesPanel(expenseService, this);
        budgetPanel = new BudgetPanel(expenseService, this);

        tabbedPane.addTab("Dashboard", overviewPanel);
        tabbedPane.addTab("Add Expense", addExpenseForm);
        tabbedPane.addTab("View Expenses", viewExpensesPanel);
        tabbedPane.addTab("Budget", budgetPanel);

        add(tabbedPane);

        refreshAll();
    }

    private JPanel buildOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(heading, BorderLayout.NORTH);

        // ---- Summary cards ----
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 12, 12));
        cardsPanel.setBackground(Color.WHITE);

        totalExpenseLabel = new JLabel();
        monthTotalLabel = new JLabel();
        budgetLabel = new JLabel();
        remainingBudgetLabel = new JLabel();

        cardsPanel.add(buildCard("Total Expenses", totalExpenseLabel, new Color(21, 101, 192)));
        cardsPanel.add(buildCard("This Month's Spending", monthTotalLabel, new Color(230, 81, 0)));
        cardsPanel.add(buildCard("Monthly Budget", budgetLabel, new Color(46, 125, 50)));
        cardsPanel.add(buildCard("Remaining Budget", remainingBudgetLabel, new Color(106, 27, 154)));

        budgetWarningLabel = new JLabel();
        budgetWarningLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        budgetWarningLabel.setForeground(new Color(198, 40, 40));
        budgetWarningLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(Color.WHITE);
        topWrapper.add(cardsPanel, BorderLayout.CENTER);
        topWrapper.add(budgetWarningLabel, BorderLayout.SOUTH);

        // ---- Center: recent expenses + category chart side by side ----
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setBackground(Color.WHITE);

        JPanel recentPanel = new JPanel(new BorderLayout(5, 5));
        recentPanel.setBackground(Color.WHITE);
        JLabel recentHeading = new JLabel("Recent Expenses");
        recentHeading.setFont(new Font("SansSerif", Font.BOLD, 16));
        recentPanel.add(recentHeading, BorderLayout.NORTH);

        recentTableModel = new DefaultTableModel(new String[]{"Title", "Amount", "Category", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentTable = new JTable(recentTableModel);
        recentTable.setRowHeight(22);
        recentPanel.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        JPanel chartWrapper = new JPanel(new BorderLayout(5, 5));
        chartWrapper.setBackground(Color.WHITE);
        JLabel chartHeading = new JLabel("Spending by Category (This Month)");
        chartHeading.setFont(new Font("SansSerif", Font.BOLD, 16));
        chartWrapper.add(chartHeading, BorderLayout.NORTH);
        chartPanel = new CategoryChartPanel();
        chartWrapper.add(chartPanel, BorderLayout.CENTER);

        centerPanel.add(recentPanel);
        centerPanel.add(chartWrapper);

        panel.add(topWrapper, BorderLayout.PAGE_START);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, accentColor),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titleLabel.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        return card;
    }

    /**
     * Recomputes every number shown on the Overview tab and tells the other
     * tabs to reload their data too. Called after any add/edit/delete/budget change.
     */
    public void refreshAll() {
        try {
            LocalDate now = LocalDate.now();
            int month = now.getMonthValue();
            int year = now.getYear();

            BigDecimal total = expenseService.getTotalExpense();
            BigDecimal monthTotal = expenseService.getMonthlyTotal(month, year);
            BigDecimal budget = expenseService.getMonthlyBudget(month, year);
            BigDecimal remaining = budget.subtract(monthTotal);

            totalExpenseLabel.setText("Rs. " + total.setScale(2, RoundingMode.HALF_UP));
            monthTotalLabel.setText("Rs. " + monthTotal.setScale(2, RoundingMode.HALF_UP));
            budgetLabel.setText("Rs. " + budget.setScale(2, RoundingMode.HALF_UP));
            remainingBudgetLabel.setText("Rs. " + remaining.setScale(2, RoundingMode.HALF_UP));

            if (budget.compareTo(BigDecimal.ZERO) > 0 && monthTotal.compareTo(budget) > 0) {
                budgetWarningLabel.setText("WARNING: You have exceeded your monthly budget!");
            } else {
                budgetWarningLabel.setText(" ");
            }

            recentTableModel.setRowCount(0);
            for (Expense e : expenseService.getRecentExpenses(8)) {
                recentTableModel.addRow(new Object[]{
                        e.getTitle(),
                        "Rs. " + e.getAmount().setScale(2, RoundingMode.HALF_UP),
                        e.getCategory(),
                        e.getDate().toString()
                });
            }

            Map<String, BigDecimal> categoryTotals = expenseService.getCategoryWiseTotals(month, year);
            chartPanel.setData(new LinkedHashMap<>(categoryTotals));

            if (viewExpensesPanel != null) {
                viewExpensesPanel.loadAllExpenses();
            }
            if (budgetPanel != null) {
                budgetPanel.refreshSummary();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load data from the database.\n" +
                    "Please check that MySQL is running and DBConnection.java has the correct username/password.\n\n" +
                    "Details: " + ex.getMessage(),
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Small inner class that draws a simple horizontal bar chart using plain
     * Java2D (Graphics2D) - no third-party charting library needed.
     */
    private static class CategoryChartPanel extends JPanel {
        private Map<String, BigDecimal> data = new LinkedHashMap<>();
        private static final Color[] PALETTE = {
                new Color(21, 101, 192), new Color(230, 81, 0), new Color(46, 125, 50),
                new Color(106, 27, 154), new Color(198, 40, 40), new Color(0, 121, 107),
                new Color(191, 54, 12), new Color(69, 90, 100)
        };

        void setData(Map<String, BigDecimal> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (data.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("No expenses recorded for this month yet.", 20, 30);
                return;
            }

            BigDecimal max = data.values().stream().reduce(BigDecimal.ZERO, BigDecimal::max);
            if (max.compareTo(BigDecimal.ZERO) == 0) {
                max = BigDecimal.ONE;
            }

            int padding = 20;
            int labelWidth = 100;
            int barHeight = 22;
            int gap = 12;
            int chartWidth = getWidth() - padding * 2 - labelWidth - 90;
            int y = padding;
            int colorIndex = 0;

            for (Map.Entry<String, BigDecimal> entry : data.entrySet()) {
                double fraction = entry.getValue().divide(max, 4, RoundingMode.HALF_UP).doubleValue();
                int barWidth = Math.max(2, (int) (chartWidth * fraction));

                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.drawString(entry.getKey(), padding, y + barHeight - 6);

                g2.setColor(PALETTE[colorIndex % PALETTE.length]);
                g2.fillRoundRect(padding + labelWidth, y, barWidth, barHeight, 6, 6);

                g2.setColor(Color.BLACK);
                g2.drawString("Rs. " + entry.getValue().setScale(2, RoundingMode.HALF_UP),
                        padding + labelWidth + barWidth + 8, y + barHeight - 6);

                y += barHeight + gap;
                colorIndex++;
            }
        }
    }
}
