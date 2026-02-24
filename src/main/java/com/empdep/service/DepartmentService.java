package com.empdep.service;

import com.empdep.entity.Department;
import com.empdep.exception.ResourceNotFoundException;
import com.empdep.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository repository;

    public Department create(Department department) {
        return repository.save(department);
    }

    public Department update(Long id, Department dept) {
        Department existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
        existing.setName(dept.getName());
        existing.setLocation(dept.getLocation());
        return repository.save(existing);
    }

    public Department getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
    }

    public List<Department> getAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        Department existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
        repository.delete(existing);
    }
}