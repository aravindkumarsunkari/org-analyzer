package com.bigcompany;

import com.bigcompany.model.Employee;
import com.bigcompany.repository.EmployeeRepository;
import com.bigcompany.service.OrganizationAnalyzer;
import com.bigcompany.service.OrganizationAnalyzer.SalaryIssue;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Main application entry.
 */
public class Main {
    public static void main(String[] args) {
        String csv = "src/main/resources/employees.csv";
        if (args.length > 0) csv = args[0];

        try {
            EmployeeRepository repo = new EmployeeRepository();
            Map<Integer, Employee> employees = repo.loadFromCsv(csv);

            OrganizationAnalyzer analyzer = new OrganizationAnalyzer();

            List<SalaryIssue> issues = analyzer.analyzeManagerSalaries(employees);
            System.out.println("\nManagers earning less than they should:");
            issues.stream().filter(s -> s.under).forEach(s -> {
                System.out.printf("  %s %s (ID %d): earns %.2f, should earn at least %.2f (diff: %.2f)\n",
                        s.manager.getFirstName(), s.manager.getLastName(), s.manager.getId(),
                        s.manager.getSalary(), s.expected, s.difference);
            });

            System.out.println("\nManagers earning more than they should:");
            issues.stream().filter(s -> !s.under).forEach(s -> {
                System.out.printf("  %s %s (ID %d): earns %.2f, should earn no more than %.2f (diff: %.2f)\n",
                        s.manager.getFirstName(), s.manager.getLastName(), s.manager.getId(),
                        s.manager.getSalary(), s.expected, s.difference);
            });

            System.out.println("\nEmployees with too long reporting line (>4):");
            Map<Employee, Integer> longLines = analyzer.employeesWithLongReportingLines(employees, 4);
            longLines.forEach((emp, extra) -> {
                System.out.printf("  %s %s (ID %d): reporting line too long by %d (depth = %d)\n",
                        emp.getFirstName(), emp.getLastName(), emp.getId(), extra, extra + 4);
            });

            System.out.printf("\nAnalyzed %d employees. CEO: %s\n", employees.size(),
                    repo.findCeo(employees).map(Employee::toString).orElse("(none found)"));

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
