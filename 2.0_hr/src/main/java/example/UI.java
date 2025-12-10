package example;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class UI {

    // Cервис работы с сотрудниками (добавление, назначение в отдел)
    private final EmployeeService employeeService;

    // Сервис работы с подразделениями (получение названий, выборки по датам)
    private final DepartmentService departmentService;

    // UI реализация ввод\вывод
    public UI(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    public void start() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                printMenu();
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> handleAddEmployee(scanner);           // Добавление сотрудника
                        case "2" -> handlePrintDepartmentsOnDate(scanner); // Отделы на дату
                        case "3" -> handlePrintDepartmentEmployees(scanner); // Сотрудники отдела за период
                        case "4" -> { System.out.println("Выход."); return; }
                        default -> System.out.println("Неизвестная команда.");
                    }
                } catch (SQLException e) {
                    System.err.println("Ошибка БД: " + e.getMessage());
                }
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Добавить сотрудника");
        System.out.println("2. Вывести все подразделения на конкретную дату");
        System.out.println("3. Вывести сотрудников подразделения за период");
        System.out.println("4. Выход");
        System.out.print("Выбор: ");
    }

    // UI получает ввод → EmployeeService делает SQL
    private void handleAddEmployee(Scanner scanner) throws SQLException {
        System.out.print("Введите ФИО сотрудника: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Введите дату найма (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();

        System.out.print("Введите ID подразделения: ");
        String depStr = scanner.nextLine().trim();

        try {
            LocalDate hireDate = LocalDate.parse(dateStr);
            int depId = Integer.parseInt(depStr);

            employeeService.addEmployee(fullName, hireDate, depId);
            System.out.println("Сотрудник добавлен.");

        } catch (DateTimeParseException e) {
            System.out.println("Неверный формат даты.");
        } catch (NumberFormatException e) {
            System.out.println("ID должен быть числом.");
        }
    }

    // Вывод сотрудников отдела за период (логика в DepartmentService)
    private void handlePrintDepartmentEmployees(Scanner scanner) throws SQLException {
        System.out.print("Введите ID подразделения: ");
        int depId = Integer.parseInt(scanner.nextLine().trim());

        String depName = departmentService.getDepartmentNameById(depId);
        if (depName == null) {
            System.out.println("Подразделение не найдено.");
            return;
        }

        try {
            System.out.print("Дата начала (YYYY-MM-DD): ");
            LocalDate start = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("Дата окончания (YYYY-MM-DD): ");
            LocalDate end = LocalDate.parse(scanner.nextLine().trim());

            System.out.println("\nСотрудники подразделения: " + depName + " (ID: " + depId + ")");
            System.out.println("Период: " + start + " → " + end + "\n");

            departmentService.printDepartmentEmployeesForPeriod(depId, start, end);

        } catch (DateTimeParseException e) {
            System.out.println("Неверный формат даты.");
        }
    }

    // Вывод отделов с сотрудниками на дату
    private void handlePrintDepartmentsOnDate(Scanner scanner) throws SQLException {
        System.out.print("Введите дату (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();

        try {
            LocalDate date = LocalDate.parse(dateStr);

            System.out.println("\nПодразделения на дату: " + date + "\n");
            departmentService.printDepartmentsWithMembersOnDate(date);

        } catch (DateTimeParseException e) {
            System.out.println("Неверный формат даты.");
        }
    }
}
