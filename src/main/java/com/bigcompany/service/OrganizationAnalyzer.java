package com.bigcompany.service;

import com.bigcompany.model.Employee;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Analyze organization: manager salary rules and reporting depth.
 */
public class OrganizationAnalyzer {

    public static class SalaryIssue {
        public final Employee manager;
        public final double expected;
        public final double difference;
        public final boolean under;

        public SalaryIssue(Employee manager, double expected, double difference, boolean under) {
            this.manager = manager;
            this.expected = expected;
            this.difference = difference;
            this.under = under;
        }
    }

    public List<SalaryIssue> analyzeManagerSalaries(Map<Integer, Employee> employees) {
        List<SalaryIssue> issues = new ArrayList<>();
        for (Employee e : employees.values()) {
            if (e.getSubordinates().isEmpty()) continue;
            double avg = e.getSubordinates().stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
            double min = avg * 1.2;
            double max = avg * 1.5;
            if (e.getSalary() < min) {
                issues.add(new SalaryIssue(e, min, min - e.getSalary(), true));
            } else if (e.getSalary() > max) {
                issues.add(new SalaryIssue(e, max, e.getSalary() - max, false));
            }
        }
        // sort by magnitude descending
        issues.sort(Comparator.comparingDouble((SalaryIssue s) -> s.difference).reversed());
        return issues;
    }

    public Map<Employee, Integer> employeesWithLongReportingLines(Map<Integer, Employee> employees, int threshold) {
        Map<Employee, Integer> result = new LinkedHashMap<>();
        for (Employee e : employees.values()) {
            int depth = managerDepth(e, employees);
            if (depth > threshold) {
                result.put(e, depth - threshold);
            }
        }
        return result;
    }

    public int managerDepth(Employee e, Map<Integer, Employee> employees) {
        int count = 0;
        Integer mgrId = e.getManagerId();
        Set<Integer> visited = new HashSet<>();
        while (mgrId != null) {
            if (visited.contains(mgrId)) {
                // cycle detected - break to avoid infinite loop
                break;
            }
            visited.add(mgrId);
            count++;
            Employee mgr = employees.get(mgrId);
            if (mgr == null) break;
            mgrId = mgr.getManagerId();
        }
        return count;
    }
}
