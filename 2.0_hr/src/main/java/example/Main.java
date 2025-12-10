package example;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            Database db = new Database();
            db.init(); // создаём таблицы при старте

            EmployeeService employeeService = new EmployeeService(db);
            DepartmentService departmentService = new DepartmentService(db);

            UI ui = new UI(employeeService, departmentService);
            ui.start();

            db.close();
        } catch (SQLException e) {
            System.err.println("Ошибка DB: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
