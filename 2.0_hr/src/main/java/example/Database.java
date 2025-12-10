package example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:sqlite:company.db";
    private Connection connection;

    public Database() throws SQLException {
        connection = DriverManager.getConnection(URL);
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) connection.close();
    }

    // создаёт таблицы, если их нет (TEXT для дат)
    public void init() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
            st.execute(
                    "CREATE TABLE IF NOT EXISTS departments (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "name TEXT NOT NULL," +
                            "parent_department_id INTEGER," +
                            "FOREIGN KEY(parent_department_id) REFERENCES departments(id) ON DELETE SET NULL" +
                            ");"
            );

            st.execute(
                    "CREATE TABLE IF NOT EXISTS employees (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "full_name TEXT NOT NULL," +
                            "hire_date TEXT NOT NULL," +           // store as 'YYYY-MM-DD'
                            "termination_date TEXT" +
                            ");"
            );

            st.execute(
                    "CREATE TABLE IF NOT EXISTS department_memberships (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "employee_id INTEGER NOT NULL," +
                            "department_id INTEGER NOT NULL," +
                            "start_date TEXT NOT NULL," +         // store as 'YYYY-MM-DD'
                            "end_date TEXT," +
                            "FOREIGN KEY(employee_id) REFERENCES employees(id) ON DELETE CASCADE," +
                            "FOREIGN KEY(department_id) REFERENCES departments(id) ON DELETE CASCADE" +
                            ");"
            );

            st.execute(
                    "CREATE TABLE IF NOT EXISTS department_parent_history (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "department_id INTEGER NOT NULL," +
                            "parent_department_id INTEGER," +
                            "start_date TEXT NOT NULL," +
                            "end_date TEXT," +
                            "FOREIGN KEY(department_id) REFERENCES departments(id) ON DELETE CASCADE," +
                            "FOREIGN KEY(parent_department_id) REFERENCES departments(id) ON DELETE SET NULL" +
                            ");"
            );
        }
    }
}
