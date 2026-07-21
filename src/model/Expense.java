package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Simple POJO (Plain Old Java Object) that represents a single expense record.
 * This class has no database or GUI logic in it - it only holds data.
 * Keeping it "dumb" like this makes it easy to reuse in the DAO, service and UI layers.
 */
public class Expense {

    private int id;
    private String title;
    private BigDecimal amount;
    private String category;
    private LocalDate date;
    private String description;

    // Used when we don't have an id yet (a brand new expense not saved to DB).
    public Expense(String title, BigDecimal amount, String category, LocalDate date, String description) {
        this(0, title, amount, category, date, description);
    }

    // Used when reading a row back from the database (id already exists).
    public Expense(int id, String title, BigDecimal amount, String category, LocalDate date, String description) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Expense{id=" + id + ", title='" + title + "', amount=" + amount +
                ", category='" + category + "', date=" + date + ", description='" + description + "'}";
    }
}
