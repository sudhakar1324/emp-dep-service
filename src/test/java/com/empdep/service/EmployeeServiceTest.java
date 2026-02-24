package com.empdep.service;

import com.empdep.entity.Employee;
import com.empdep.exception.ResourceNotFoundException;
import com.empdep.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {
    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    private Employee emp;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        emp = new Employee(null, "Alice", 30, "F", 50000.0, null);
    }

    @Test
    void createShouldCallSave() {
        when(repository.save(any())).thenReturn(emp);
        Employee result = service.create(emp);
        assertEquals(emp, result);
        verify(repository).save(emp);
    }

    @Test
    void getAllReturnsList() {
        when(repository.findAll()).thenReturn(Collections.singletonList(emp));
        assertEquals(1, service.getAll().size());
    }

    @Test
    void getByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(emp));
        assertEquals(emp, service.getById(1L));
    }

    @Test
    void getByIdNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getById(1L));
    }

    @Test
    void updateWhenMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, emp));
    }

    @Test
    void updateSuccess() {
        Employee existing = new Employee(1L, "Alice", 30, "F", 50000.0, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenReturn(existing);
        Employee updated = service.update(1L, emp);
        assertEquals("Alice", updated.getFirstName());
        verify(repository).save(existing);
    }

    @Test
    void deleteMissingThrows() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(1L));
    }

    @Test
    void deleteSuccess() {
        Employee existing = new Employee(1L, "Alice", 30, "F", 50000.0, null);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        service.delete(1L);
        verify(repository).delete(existing);
    }
}