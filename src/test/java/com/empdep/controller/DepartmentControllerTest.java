package com.empdep.controller;

import com.empdep.entity.Department;
import com.empdep.service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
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

@WebMvcTest(controllers = DepartmentController.class)
@org.springframework.context.annotation.Import(com.empdep.config.SecurityConfig.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DepartmentService service;

    private Department dept;

    @BeforeEach
    void setUp() {
        dept = new Department(1L, "HR", "NY", null);
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllAsUser() throws Exception {
        when(service.getAll()).thenReturn(Collections.singletonList(dept));
        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("HR"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createAsAdmin() throws Exception {
        when(service.create(any(Department.class))).thenReturn(dept);
        mockMvc.perform(post("/api/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"HR\",\"location\":\"NY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(".name").value("HR"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createForbiddenForUser() throws Exception {
        mockMvc.perform(post("/api/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"HR\",\"location\":\"NY\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateDept() throws Exception {
        Department updated = new Department(1L, "HR", "NY", null);
        when(service.update(eq(1L), any(Department.class))).thenReturn(updated);
        mockMvc.perform(put("/api/departments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"HR\",\"location\":\"NY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(".location").value("NY"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteDept() throws Exception {
        mockMvc.perform(delete("/api/departments/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validationErrorReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"location\":\"NY\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getByIdNotFound() throws Exception {
        when(service.getById(2L)).thenThrow(new com.empdep.exception.ResourceNotFoundException("not"));
        mockMvc.perform(get("/api/departments/2"))
                .andExpect(status().isNotFound());
    }
}