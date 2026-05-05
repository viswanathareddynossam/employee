package com.employee.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employee.service.EmployeeService;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

	 private final EmployeeService service;

	    public EmployeeController(EmployeeService service) {
	        this.service = service;
	    }

	    @PostMapping("/load")
	    public String loadCSV(@RequestParam String filePath) {
	        service.loadEmployeesFromCSV(filePath);
	        return "Employees loaded successfully";
	    }

	    @GetMapping("/salaryAnalysis")
	    public String salaryAnalysis() {
	        service.analyzeSalaries();
	        return "Salary analysis completed (check logs)";
	    }

	    @GetMapping("/depthAnalysis")
	    public String depthAnalysis() {
	        service.analyzeReportingDepth();
	        return "Depth analysis completed (check logs)";
	    }
	}