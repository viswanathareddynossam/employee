package com.employee.service;

public interface EmployeeService {
	
	void loadEmployeesFromCSV(String filePath);

    void analyzeSalaries();

    void analyzeReportingDepth();
}
