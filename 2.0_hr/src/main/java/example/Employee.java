package example;

import java.time.LocalDate;
//данные сотрудника
public class Employee {
    private final int id;
    private final String fullName;
    private final LocalDate hireDate;
    private final LocalDate terminationDate;

    public Employee(int id, String fullName, LocalDate hireDate, LocalDate terminationDate) {
        this.id = id;
        this.fullName = fullName;
        this.hireDate = hireDate;
        this.terminationDate = terminationDate;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public LocalDate getHireDate() { return hireDate; }
    public LocalDate getTerminationDate() { return terminationDate; }
}
