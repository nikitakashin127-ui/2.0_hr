package example;

import java.sql.*;
import java.time.LocalDate;
// SQL-запросы, связанные с отделами
public class DepartmentService {
    private final Database db;

    public DepartmentService(Database db) {
        this.db = db;
    }
    //   получить имя подразделения по его ID
    public String getDepartmentNameById(int id) throws SQLException {
        String sql = "SELECT name FROM departments WHERE id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        }
        return null;
    }

    //Вывод подразделений, в которых были сотрудники на указанную дату

    public void printDepartmentsWithMembersOnDate(LocalDate date) throws SQLException {
        String sql = """
                SELECT DISTINCT d.name
                FROM departments d
                JOIN department_memberships dm ON d.id = dm.department_id
                WHERE dm.start_date <= ?
                  AND (dm.end_date IS NULL OR dm.end_date >= ?)
                ORDER BY d.name
                """;

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, date.toString());
            ps.setString(2, date.toString());

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.println(rs.getString("name"));
                }
                if (!found) {
                    System.out.println("(нет подразделений)");
                }
            }
        }
    }

    // Сотрудники подразделения за период
    public void printDepartmentEmployeesForPeriod(
            int departmentId,
            LocalDate periodStart,
            LocalDate periodEnd
    ) throws SQLException {

        if (periodStart.isAfter(periodEnd)) {
            System.out.println("Дата начала позже даты окончания.");
            return;
        }

        String sql = """
                SELECT e.full_name, dm.start_date, dm.end_date
                FROM department_memberships dm
                JOIN employees e ON e.id = dm.employee_id
                WHERE dm.department_id = ?
                  AND dm.start_date <= ?
                  AND (dm.end_date IS NULL OR dm.end_date >= ?)
                ORDER BY e.full_name
                """;

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            ps.setString(2, periodEnd.toString());
            ps.setString(3, periodStart.toString());

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    found = true;
                    String fullName = rs.getString("full_name");

                    System.out.println("- " + fullName);
                }

                if (!found) {
                    System.out.println("Никто не найден.");
                }
            }
        }
    }
}
