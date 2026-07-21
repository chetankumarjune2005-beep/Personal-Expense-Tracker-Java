package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place that knows how to open a connection to the MySQL database.
 *
 * IMPORTANT: Change USERNAME and PASSWORD below to match your own MySQL setup.
 * This is the ONLY file you should need to edit to point the app at your database.
 */
public class DBConnection {

    // If your MySQL server runs on a different host/port, change it here.
    private static final String URL = "jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD =  System.getenv("DB_PASSWORD");

    /**
     * Opens and returns a new connection to the expense_tracker database.
     * The caller is responsible for closing it (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Loads the MySQL JDBC driver class. Modern JDBC drivers register
            // themselves automatically, but doing this explicitly gives a much
            // clearer error message if the connector JAR is missing.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found on the classpath. " +
                    "Make sure mysql-connector-j-x.x.x.jar is added to your project's lib folder.", e);
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
