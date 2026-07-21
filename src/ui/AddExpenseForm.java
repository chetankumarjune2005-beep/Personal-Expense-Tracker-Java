package ui;

import service.ExpenseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Panel that lets the user add a brand new expense.
 * After a successful save it calls dashboard.refreshAll() so every other
 * tab (summary totals, recent expenses, expense table) stays in sync.
 */
public class AddExpenseForm extends JPanel {

    private final ExpenseService expenseService;
    private final Dashboard dashboard;

    private JTextField titleField;
    private JTextField amountField;
    private JComboBox<String> categoryCombo;
    private JTextField dateField;
    private JTextArea descriptionArea;

    public AddExpenseForm(ExpenseService expenseService, Dashboard dashboard) {
        this.expenseService = expenseService;
        this.dashboard = dashboard;
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        JLabel heading = new JLabel("Add New Expense");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("SansSerif", Font.PLAIN, 14);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(labelFont);
        formPanel.add(titleLabel, gbc);
        titleField = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(titleField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel amountLabel = new JLabel("Amount (Rs.):");
        amountLabel.setFont(labelFont);
        formPanel.add(amountLabel, gbc);
        amountField = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(amountField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setFont(labelFont);
        formPanel.add(categoryLabel, gbc);
        categoryCombo = new JComboBox<>(ExpenseService.CATEGORIES);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(categoryCombo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel dateLabel = new JLabel("Date (yyyy-MM-dd):");
        dateLabel.setFont(labelFont);
        formPanel.add(dateLabel, gbc);
        dateField = new JTextField(LocalDate.now().toString(), 20);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(dateField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(labelFont);
        formPanel.add(descLabel, gbc);
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        gbc.gridx = 1; gbc.weightx = 1; gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(descScroll, gbc);
        row++;

        gbc.gridx = 1; gbc.gridy = row; gbc.anchor = GridBagConstraints.EAST;
        JButton addButton = new JButton("Add Expense");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        addButton.setBackground(new Color(46, 125, 50));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> handleAddExpense());
        formPanel.add(addButton, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    private void handleAddExpense() {
        try {
            expenseService.addExpense(
                    titleField.getText(),
                    amountField.getText(),
                    (String) categoryCombo.getSelectedItem(),
                    dateField.getText(),
                    descriptionArea.getText()
            );
            JOptionPane.showMessageDialog(this, "Expense added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            dashboard.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        titleField.setText("");
        amountField.setText("");
        categoryCombo.setSelectedIndex(0);
        dateField.setText(LocalDate.now().toString());
        descriptionArea.setText("");
    }
}
