package com.bigcompany.repository;

import com.bigcompany.model.Employee;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Loads employees from CSV and builds hierarchy.
 *
 * CSV format: Id,firstName,lastName,salary,managerId
 */
public class EmployeeRepository {

    public Map<Integer, Employee> loadFromCsv(String path) throws IOException {
        Map<Integer, Employee> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                // split but allow names containing commas by limiting to 5 parts
                String[] parts = line.split(",", 5);
                if (parts.length < 4) continue;
                int id = Integer.parseInt(parts[0].trim());
                String first = parts[1].trim();
                String last = parts[2].trim();
                double salary = Double.parseDouble(parts[3].trim());
                Integer managerId = null;
                if (parts.length >= 5) {
                    String m = parts[4].trim();
                    if (!m.isEmpty()) managerId = Integer.parseInt(m);
                }
                Employee e = new Employee(id, first, last, salary, managerId);
                map.put(id, e);
            }
        }

        // build hierarchy (attach subordinates)
        for (Employee e : map.values()) {
            Integer mgrId = e.getManagerId();
            if (mgrId != null) {
                Employee m = map.get(mgrId);
                if (m != null) {
                    m.getSubordinates().add(e);
                }
            }
        }
        return map;
    }

    public Optional<Employee> findCeo(Map<Integer, Employee> map) {
        return map.values().stream().filter(e -> e.getManagerId() == null).findFirst();
    }
}
