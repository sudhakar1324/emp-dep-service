package com.empdep.controller;

import com.empdep.entity.Employee;
import com.empdep.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EmployeeController.class)
@org.springframework.context.annotation.Import(com.empdep.config.SecurityConfig.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService service;

    private Employee emp;

    @BeforeEach
    void setUp() {
        emp = new Employee(1L, "Alice", 30, "F", 50000.0, null);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllAsUser() throws Exception {
        when(service.getAll()).thenReturn(Collections.singletonList(emp));
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Alice"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAsAdmin() throws Exception {
        when(service.create(any(Employee.class))).thenReturn(emp);
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Alice\",\"age\":30,\"gender\":\"F\",\"salary\":50000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(".firstName").value("Alice"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createForbiddenForUser() throws Exception {
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Alice\",\"age\":30,\"gender\":\"F\",\"salary\":50000.0}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateEmp() throws Exception {
        Employee updated = new Employee(1L, "Alice", 30, "F", 50000.0, null);
        when(service.update(eq(1L), any(Employee.class))).thenReturn(updated);
        mockMvc.perform(put("/api/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Alice\",\"age\":30,\"gender\":\"F\",\"salary\":50000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(".firstName").value("Alice"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmp() throws Exception {
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validationErrorEmp() throws Exception {
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"\",\"age\":17,\"gender\":\"X\",\"salary\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getEmpNotFound() throws Exception {
        when(service.getById(2L)).thenThrow(new com.empdep.exception.ResourceNotFoundException("not"));
        mockMvc.perform(get("/api/employees/2"))
                .andExpect(status().isNotFound());
    }
}