package example;
import java.sql.*;
import java.time.LocalDate;

// управление привязкой сотрудников к отделам.
public class DepartmentMembershipService {

    private final Connection connection;

    public DepartmentMembershipService(Connection connection) {
        this.connection = connection;
    }

    public void addMembership(int employeeId, int departmentId,
                              LocalDate startDate, LocalDate endDate) throws SQLException {
        // факт участия сотрудника в подразделении.
        String sql = """
            INSERT INTO department_memberships
            (employee_id, department_id, start_date, end_date)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ps.setInt(2, departmentId);
            ps.setString(3, startDate.toString());

            if (endDate != null)
                ps.setString(4, endDate.toString());
            else
                ps.setNull(4, Types.NULL);

            ps.executeUpdate();
        }
    }
    // принадлежность в указанном периоде
    public ResultSet getMembershipsForPeriod(LocalDate from, LocalDate to) throws SQLException {
        String sql = """
            SELECT *
            FROM department_memberships
            WHERE start_date <= ?
              AND (end_date IS NULL OR end_date >= ?)
        """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, to.toString());
        ps.setString(2, from.toString());
        return ps.executeQuery();
    }
    // отделы с участникам в периоде
    public ResultSet getDepartmentsAtDate(LocalDate date) throws SQLException {
        String sql = """
            SELECT *
            FROM department_memberships
            WHERE start_date <= ?
              AND (end_date IS NULL OR end_date >= ?)
        """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, date.toString());
        ps.setString(2, date.toString());
        return ps.executeQuery();
    }
}
