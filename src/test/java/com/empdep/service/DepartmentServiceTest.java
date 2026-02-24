package com.empdep.service;

import com.empdep.entity.Department;
import com.empdep.exception.ResourceNotFoundException;
import com.empdep.repository.DepartmentRepository;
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

class DepartmentServiceTest {
    @Mock
    private DepartmentRepository repository;

    @InjectMocks
    private DepartmentService service;

    private Department dept;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dept = new Department(null, "HR", "NY", null);
    }

    @Test
    void createShouldCallSave() {
        when(repository.save(any())).thenReturn(dept);
        Department result = service.create(dept);
        assertEquals(dept, result);
        verify(repository).save(dept);
    }

    @Test
    void getAllReturnsList() {
        when(repository.findAll()).thenReturn(Collections.singletonList(dept));
        assertEquals(1, service.getAll().size());
    }

    @Test
    void getByIdFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(dept));
        assertEquals(dept, service.getById(1L));
    }

    @Test
    void getByIdNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getById(1L));
    }

    @Test
    void updateWhenMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, dept));
    }

    @Test
    void updateSuccess() {
        Department saved = new Department(1L, "HR", "NY", null);
        when(repository.findById(1L)).thenReturn(Optional.of(saved));
        when(repository.save(any())).thenReturn(saved);
        Department result = service.update(1L, dept);
        assertEquals("NY", result.getLocation());
        verify(repository).save(saved);
    }

    @Test
    void deleteMissingThrows() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(1L));
    }

    @Test
    void deleteSuccess() {
        Department existing = new Department(1L, "HR", "NY", null);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        service.delete(1L);
        verify(repository).delete(existing);
    }
}