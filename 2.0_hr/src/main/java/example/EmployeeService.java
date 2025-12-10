package example;

import java.sql.*;
import java.time.LocalDate;

public class EmployeeService {
    private final Database db;

    public EmployeeService(Database db) {
        this.db = db;
    }

    // --- 1. Добавить сотрудника БЕЗ департамента ---
    public void addEmployee(String fullName, LocalDate hireDate) throws SQLException {
        String sql = "INSERT INTO employees(full_name, hire_date) VALUES (?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, hireDate.toString());
            ps.executeUpdate();
        }
    }

    // --- 2. Добавить сотрудника и назначить в отдел ---
    public void addEmployee(String fullName, LocalDate hireDate, int departmentId) throws SQLException {
        String sql = "INSERT INTO employees(full_name, hire_date) VALUES (?, ?)";

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // создаём сотрудника
            ps.setString(1, fullName);
            ps.setString(2, hireDate.toString());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (!rs.next()) throw new SQLException("Не удалось получить ID сотрудника.");
            int employeeId = rs.getInt(1);

            // назначаем в отдел
            addEmployeeToDepartment(employeeId, departmentId, hireDate);
        }
    }

    public void addEmployee(String fullName, LocalDate hireDate, Integer departmentId) throws SQLException {
        if (departmentId == null) {
            addEmployee(fullName, hireDate);
        } else {
            addEmployee(fullName, hireDate, departmentId);
        }
    }

    // --- 4. Назначение сотрудника в отдел ---
    public void addEmployeeToDepartment(int empId, int depId, LocalDate startDate) throws SQLException {
        String sql = "INSERT INTO department_memberships(employee_id, department_id, start_date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, depId);
            ps.setString(3, startDate.toString());
            ps.executeUpdate();
        }
    }

    // --- 5. Закрыть членство ---
    public void endMembership(int employeeId, int departmentId, LocalDate endDate) throws SQLException {
        String sql = "UPDATE department_memberships " +
                "SET end_date = ? " +
                "WHERE employee_id = ? AND department_id = ? AND end_date IS NULL";

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, endDate.toString());
            ps.setInt(2, employeeId);
            ps.setInt(3, departmentId);
            ps.executeUpdate();
        }
    }

    // --- 6. Найти сотрудника по имени ---
    public int findEmployeeIdByName(String fullName) throws SQLException {
        String sql = "SELECT id FROM employees WHERE full_name = ? LIMIT 1";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, fullName);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("id") : -1;
        }
    }
}
