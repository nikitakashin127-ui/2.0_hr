package example;
//данные отдела
public class Department {
    private final int id;
    private final String name;
    private final Integer parentDepartmentId;

    public Department(int id, String name, Integer parentDepartmentId) {
        this.id = id;
        this.name = name;
        this.parentDepartmentId = parentDepartmentId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Integer getParentDepartmentId() { return parentDepartmentId; }
}
