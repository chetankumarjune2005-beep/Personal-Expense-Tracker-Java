package ui;

import service.ExpenseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Panel that lets the user set the budget for a chosen month/year and
 * shows how much of that budget has been spent so far.
 */
public class BudgetPanel extends JPanel {

    private final ExpenseService expenseService;
    private final Dashboard dashboard;

    private JComboBox<String> monthCombo;
    private JSpinner yearSpinner;
    private JTextField amountField;

    private JLabel currentBudgetLabel;
    private JLabel spentLabel;
    private JLabel remainingLabel;
    private JLabel warningLabel;

    public BudgetPanel(ExpenseService expenseService, Dashboard dashboard) {
        this.expenseService = expenseService;
        this.dashboard = dashboard;
        buildUI();
        refreshSummary();
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JLabel heading = new JLabel("Budget Management");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        LocalDate now = LocalDate.now();

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Month:"), gbc);
        monthCombo = new JComboBox<>();
        for (Month m : Month.values()) {
            monthCombo.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        }
        monthCombo.setSelectedIndex(now.getMonthValue() - 1);
        gbc.gridx = 1;
        formPanel.add(monthCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Year:"), gbc);
        yearSpinner = new JSpinner(new SpinnerNumberModel(now.getYear(), now.getYear() - 5, now.getYear() + 5, 1));
        // Disable grouping separators (e.g. "2,026") in the spinner's display.
        JSpinner.NumberEditor yearEditor = new JSpinner.NumberEditor(yearSpinner, "#");
        yearSpinner.setEditor(yearEditor);
        gbc.gridx = 1;
        formPanel.add(yearSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Budget Amount (Rs.):"), gbc);
        amountField = new JTextField(15);
        gbc.gridx = 1;
        formPanel.add(amountField, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        JButton setBudgetButton = new JButton("Set Budget");
        setBudgetButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        setBudgetButton.setBackground(new Color(21, 101, 192));
        setBudgetButton.setForeground(Color.WHITE);
        setBudgetButton.setFocusPainted(false);
        setBudgetButton.addActionListener(e -> handleSetBudget());
        formPanel.add(setBudgetButton, gbc);

        // Refresh the summary whenever the user changes which month/year they're looking at.
        monthCombo.addActionListener(e -> refreshSummary());
        yearSpinner.addChangeListener(e -> refreshSummary());

        add(formPanel, BorderLayout.CENTER);

        // ---- Summary section ----
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBackground(new Color(245, 245, 245));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(15, 15, 15, 15)));

        Font summaryFont = new Font("SansSerif", Font.PLAIN, 15);

        currentBudgetLabel = new JLabel();
        currentBudgetLabel.setFont(summaryFont);
        spentLabel = new JLabel();
        spentLabel.setFont(summaryFont);
        remainingLabel = new JLabel();
        remainingLabel.setFont(summaryFont);
        warningLabel = new JLabel();
        warningLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        warningLabel.setForeground(new Color(198, 40, 40));

        summaryPanel.add(currentBudgetLabel);
        summaryPanel.add(Box.createVerticalStrut(6));
        summaryPanel.add(spentLabel);
        summaryPanel.add(Box.createVerticalStrut(6));
        summaryPanel.add(remainingLabel);
        summaryPanel.add(Box.createVerticalStrut(10));
        summaryPanel.add(warningLabel);

        add(summaryPanel, BorderLayout.SOUTH);
    }

    private void handleSetBudget() {
        int month = monthCombo.getSelectedIndex() + 1;
        int year = (int) yearSpinner.getValue();

        try {
            expenseService.setMonthlyBudget(month, year, amountField.getText());
            JOptionPane.showMessageDialog(this, "Budget saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            amountField.setText("");
            refreshSummary();
            dashboard.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Refreshes the summary labels for whichever month/year is currently selected. */
    public void refreshSummary() {
        int month = monthCombo.getSelectedIndex() + 1;
        int year = (int) yearSpinner.getValue();

        try {
            BigDecimal budget = expenseService.getMonthlyBudget(month, year);
            BigDecimal spent = expenseService.getMonthlyTotal(month, year);
            BigDecimal remaining = budget.subtract(spent);

            currentBudgetLabel.setText("Budget for this month: Rs. " + budget.setScale(2, RoundingMode.HALF_UP));
            spentLabel.setText("Spent so far: Rs. " + spent.setScale(2, RoundingMode.HALF_UP));
            remainingLabel.setText("Remaining: Rs. " + remaining.setScale(2, RoundingMode.HALF_UP));

            if (budget.compareTo(BigDecimal.ZERO) > 0 && spent.compareTo(budget) > 0) {
                warningLabel.setText("WARNING: You have exceeded your budget for this month!");
            } else {
                warningLabel.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
