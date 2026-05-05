package com.employee.service.impl;

import com.employee.entity.Employee;
import com.employee.repository.EmployeeRepository;
import com.employee.service.EmployeeService;

import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

@Service
public class EmployeeServiceImpl implements EmployeeService {

	 private final EmployeeRepository repository;

	    private Map<Integer, Employee> map = new HashMap<>();
	    private Employee ceo;

	    public EmployeeServiceImpl(EmployeeRepository repository) {
	        this.repository = repository;
	    }

	    @Override
	    public void loadEmployeesFromCSV(String file) {
	        try {
	            BufferedReader br = new BufferedReader(new FileReader(file));
	            String line;

	            while ((line = br.readLine()) != null) {
	                String[] parts = line.split(",");

	                int id = Integer.parseInt(parts[0].trim());
	                String firstName = parts[1].trim();
	                String lastName = parts[2].trim();
	                double salary = Double.parseDouble(parts[3].trim());

	                Integer managerId = null;
	                if (parts.length > 4 && !parts[4].trim().isEmpty()) {
	                    managerId = Integer.parseInt(parts[4].trim());
	                }

	                Employee emp = new Employee(id, firstName, lastName, salary, managerId);
	                map.put(id, emp);
	                repository.save(emp);
	            }

	            br.close();

	            buildHierarchy();

	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    private void buildHierarchy() {
	        for (Employee emp : map.values()) {
	            if (emp.getManagerId() == null) {
	                ceo = emp;
	            } else {
	                Employee manager = map.get(emp.getManagerId());
	                if (manager != null) {
	                    manager.getSubordinates().add(emp);
	                }
	            }
	        }
	    }

	    @Override
	    public void analyzeSalaries() {
	        System.out.println("---- Salary Analysis ----");

	        for (Employee manager : map.values()) {
	            if (manager.getSubordinates().isEmpty()) continue;

	            double avg = manager.getSubordinates().stream()
	                    .mapToDouble(e -> e.getSalary())
	                    .average()
	                    .orElse(0);

	            double minAllowed = avg * 1.2;
	            double maxAllowed = avg * 1.5;

	            if (manager.getSalary() < minAllowed) {
	                System.out.println(manager.getFullName() +
	                        " earns LESS by " + (minAllowed - manager.getSalary()));
	            } else if (manager.getSalary() > maxAllowed) {
	                System.out.println(manager.getFullName() +
	                        " earns MORE by " + (manager.getSalary() - maxAllowed));
	            }
	        }
	    }

	    @Override
	    public void analyzeReportingDepth() {
	        System.out.println("---- Reporting Line Analysis ----");
	        dfs(ceo, 0);
	    }

	    private void dfs(Employee emp, int depth) {
	        if (emp == null) return;

	        if (depth > 4) {
	            System.out.println(emp.getFullName() +
	                    " has too long reporting line by " + (depth - 4));
	        }

	        for (Employee sub : emp.getSubordinates()) {
	            dfs(sub, depth + 1);
	        }
	    }
	}