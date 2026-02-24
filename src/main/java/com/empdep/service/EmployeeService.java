package com.empdep.service;

import com.empdep.entity.Employee;
import com.empdep.exception.ResourceNotFoundException;
import com.empdep.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository repository;

    public Employee create(Employee emp) {
        return repository.save(emp);
    }

    public Employee update(Long id, Employee emp) {
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        existing.setFirstName(emp.getFirstName());
        existing.setAge(emp.getAge());
        existing.setGender(emp.getGender());
        existing.setSalary(emp.getSalary());
        existing.setDepartment(emp.getDepartment());
        return repository.save(existing);
    }

    public Employee getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    public List<Employee> getAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        repository.delete(existing);
    }
}