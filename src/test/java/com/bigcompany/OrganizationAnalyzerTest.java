package com.bigcompany;

import com.bigcompany.model.Employee;
import com.bigcompany.service.OrganizationAnalyzer;
import com.bigcompany.service.OrganizationAnalyzer.SalaryIssue;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * Extended unit tests for OrganizationAnalyzer.
 */
public class OrganizationAnalyzerTest {

    private OrganizationAnalyzer analyzer;

    @BeforeEach
    public void setup() {
        analyzer = new OrganizationAnalyzer();
    }

    /**
     * Test underpaid and overpaid managers in a small hierarchy.
     */
    @Test
    public void testManagerSalaryIssues() {
        Employee manager = new Employee(1, "Alice", "Manager", 120000.0, null);
        Employee e1 = new Employee(2, "Bob", "Emp", 40000.0, 1);
        Employee e2 = new Employee(3, "Carol", "Emp", 45000.0, 1);
        manager.getSubordinates().add(e1);
        manager.getSubordinates().add(e2);

        Map<Integer, Employee> map = Map.of(1, manager, 2, e1, 3, e2);

        // Average subordinate salary = 42500
        List<SalaryIssue> issues = analyzer.analyzeManagerSalaries(map);
        Assertions.assertEquals(1, issues.size(), "One salary issue expected");
        SalaryIssue issue = issues.get(0);
        Assertions.assertFalse(issue.under, "Manager should be overpaid");
        Assertions.assertEquals(63750.0, issue.expected, 0.01, "Expected max salary check");
    }

    /**
     * Test reporting line depth calculation.
     */
    @Test
    public void testReportingLineDepth() {
        Employee ceo = new Employee(1, "John", "CEO", 250000, null);
        Employee m1 = new Employee(2, "Manager1", "X", 120000, 1);
        Employee m2 = new Employee(3, "Manager2", "Y", 110000, 2);
        Employee e1 = new Employee(4, "Employee", "A", 50000, 3);

        m2.getSubordinates().add(e1);
        m1.getSubordinates().add(m2);
        ceo.getSubordinates().add(m1);

        Map<Integer, Employee> map = Map.of(1, ceo, 2, m1, 3, m2, 4, e1);

        int depthE1 = analyzer.managerDepth(e1, map);
        Assertions.assertEquals(3, depthE1, "Employee reporting depth should be 3");

        Map<Employee, Integer> longLines = analyzer.employeesWithLongReportingLines(map, 2);
        Assertions.assertEquals(1, longLines.size(), "Only one employee should exceed threshold");
        Assertions.assertTrue(longLines.containsKey(e1));
        Assertions.assertEquals(1, longLines.get(e1), "Extra depth beyond threshold should be 1");
    }

    /**
     * Test handling of cycles in hierarchy (should not infinite loop).
     */
    @Test
    public void testCycleDetection() {
        Employee a = new Employee(1, "A", "X", 100000, 3); // points to C
        Employee b = new Employee(2, "B", "Y", 90000, 1);  // points to A
        Employee c = new Employee(3, "C", "Z", 95000, 2);  // points to B → cycle

        a.getSubordinates().add(b);
        b.getSubordinates().add(c);
        c.getSubordinates().add(a);

        Map<Integer, Employee> map = Map.of(1, a, 2, b, 3, c);

        int depthA = analyzer.managerDepth(a, map);
        int depthB = analyzer.managerDepth(b, map);
        int depthC = analyzer.managerDepth(c, map);

        // Should stop at cycle without infinite loop
        Assertions.assertTrue(depthA > 0);
        Assertions.assertTrue(depthB > 0);
        Assertions.assertTrue(depthC > 0);
    }

    /**
     * Test employee with no subordinates should not produce salary issue.
     */
    @Test
    public void testEmployeeWithoutSubordinates() {
        Employee e = new Employee(1, "Solo", "Emp", 50000, null);
        Map<Integer, Employee> map = Map.of(1, e);
        List<SalaryIssue> issues = analyzer.analyzeManagerSalaries(map);
        Assertions.assertTrue(issues.isEmpty(), "No issues for employees without subordinates");
    }

    /**
     * Test multiple managers at different levels.
     */
    @Test
    public void testMultipleManagers_includingCEO() {
        Employee ceo = new Employee(1, "CEO", "X", 250000, null);
        Employee m1 = new Employee(2, "M1", "A", 150000, 1);
        Employee m2 = new Employee(3, "M2", "B", 120000, 1);
        Employee e1 = new Employee(4, "E1", "X", 40000, 2);
        Employee e2 = new Employee(5, "E2", "Y", 50000, 2);
        Employee e3 = new Employee(6, "E3", "Z", 45000, 3);

        m1.getSubordinates().add(e1);
        m1.getSubordinates().add(e2);
        m2.getSubordinates().add(e3);
        ceo.getSubordinates().add(m1);
        ceo.getSubordinates().add(m2);

        Map<Integer, Employee> map = Map.of(1, ceo, 2, m1, 3, m2, 4, e1, 5, e2, 6, e3);

        List<SalaryIssue> issues = analyzer.analyzeManagerSalaries(map);
        Assertions.assertEquals(3, issues.size(), "Three managers should have salary issues including CEO");
    }
}
