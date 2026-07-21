# Personal Expense Tracker

A desktop expense tracking application built with **Java, Swing, and MySQL**. Track your daily spending, set monthly budgets, and get a clear picture of where your money is going — all through a clean, professional GUI.

---

## Overview

Personal Expense Tracker is a standalone Java desktop application that lets users record, categorize, and analyze their personal expenses. It uses **Java Swing** for the user interface, **JDBC** for database connectivity, and **MySQL** for persistent storage. The project follows a layered architecture (Model → DAO → Service → UI) to keep the code organized, testable, and easy to explain in an interview.

---

## Features

- **Dashboard** — at-a-glance view of total expenses, this month's spending, monthly budget, remaining budget, and recent transactions, plus a simple category-wise spending chart.
- **Expense Management** — add, view, edit, and delete expenses (title, amount, category, date, description).
- **Categories** — Food, Travel, Shopping, Bills, Education, Entertainment, Health, Other.
- **Search & Filter** — search by title, filter by category, filter by month.
- **Budget Management** — set a monthly budget, automatic remaining-budget calculation, and a warning when you overspend.
- **Expense Summary** — total spending, current month spending, category-wise totals.
- **CSV Export** — export all expenses to a CSV file of your choice via a file save dialog.

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java (Core Java, OOP) | Application logic |
| Java Swing | Graphical user interface |
| MySQL | Persistent data storage |
| JDBC (MySQL Connector/J) | Database connectivity |
| BigDecimal | Accurate financial calculations |

No frameworks (like Spring) are used — this keeps the codebase simple and beginner-friendly while still following good software design practices.

---

## Project Structure

```
PersonalExpenseTracker/
│
├── src/
│   ├── model/
│   │   └── Expense.java              # Plain data object representing one expense
│   │
│   ├── dao/
│   │   ├── DBConnection.java         # Opens the JDBC connection to MySQL
│   │   ├── ExpenseDAO.java           # CRUD + search/filter/aggregate SQL for expenses
│   │   └── BudgetDAO.java            # CRUD SQL for the monthly budget
│   │
│   ├── service/
│   │   └── ExpenseService.java       # Validation + business logic, used by the UI
│   │
│   ├── ui/
│   │   ├── Dashboard.java            # Main window (JFrame) with tabs + overview
│   │   ├── AddExpenseForm.java       # "Add Expense" tab
│   │   ├── ViewExpensesPanel.java    # "View Expenses" tab (table, search, edit, delete, export)
│   │   └── BudgetPanel.java          # "Budget" tab
│   │
│   └── Main.java                     # Application entry point
│
├── database/
│   └── expense_tracker.sql           # Database + table creation script
│
├── README.md
└── .gitignore
```

---

## Database Setup

1. Make sure MySQL Server is installed and running.
2. Open a MySQL client (MySQL Workbench, phpMyAdmin, or the terminal).
3. Run the script at `database/expense_tracker.sql`. From a terminal:
   ```
   mysql -u root -p < database/expense_tracker.sql
   ```
   This creates the `expense_tracker` database along with the `expenses` and `budgets` tables (and a few sample rows so the dashboard isn't empty on first run).

---

## Installation & JDBC Setup (VS Code, Windows)

1. Install **Java JDK 17+** and the **Extension Pack for Java** in VS Code.
2. Clone or copy this project folder anywhere on your machine.
3. Download **MySQL Connector/J** (the `.jar` file) from the official MySQL site.
4. Create a `lib` folder in the project root (if it doesn't already exist) and place the downloaded `mysql-connector-j-x.x.x.jar` inside it.
5. Add the jar to your VS Code Java project's referenced libraries (see the detailed steps shared alongside this project, or `.vscode/settings.json` → `java.project.referencedLibraries`).
6. Open `src/dao/DBConnection.java` and update `USERNAME` and `PASSWORD` to match your local MySQL credentials.

---

## How to Run

1. Make sure MySQL is running and the `expense_tracker` database has been created (see **Database Setup** above).
2. Open the project folder in VS Code.
3. Open `src/Main.java`.
4. Click **Run** (the ▶ button above `main`) or press `Ctrl+F5`.
5. The Dashboard window should open.

---

## Screenshots

> _Add screenshots here after running the app._

- Dashboard Overview: `screenshots/dashboard.png`
- Add Expense: `screenshots/add-expense.png`
- View Expenses: `screenshots/view-expenses.png`
- Budget Management: `screenshots/budget.png`

---

## Author's Note

This project was built as a resume/portfolio project to demonstrate Core Java, OOP, Swing GUI development, and JDBC/MySQL integration using a layered (Model-DAO-Service-UI) architecture.
