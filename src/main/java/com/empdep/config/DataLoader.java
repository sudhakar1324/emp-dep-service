package com.empdep.config;

import com.empdep.entity.Department;
import com.empdep.entity.Employee;
import com.empdep.service.DepartmentService;
import com.empdep.service.EmployeeService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader {
    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    @PostConstruct
    public void loadData() {
        if (departmentService.getAll().isEmpty()) {
            Department d1 = departmentService.create(new Department(null, "HR", "New York", null));
            Department d2 = departmentService.create(new Department(null, "IT", "San Francisco", null));
            Department d3 = departmentService.create(new Department(null, "Finance", "Chicago", null));

            employeeService.create(new Employee(null, "Alice", 30, "F", 60000.0, d1));
            employeeService.create(new Employee(null, "Bob", 45, "M", 75000.0, d1));
            employeeService.create(new Employee(null, "Charlie", 28, "M", 85000.0, d2));
            employeeService.create(new Employee(null, "Diane", 35, "F", 90000.0, d2));
            employeeService.create(new Employee(null, "Evan", 50, "M", 95000.0, d3));
            employeeService.create(new Employee(null, "Fiona", 26, "F", 55000.0, d3));

            log.info("Inserted sample departments and employees");
        }
    }
}