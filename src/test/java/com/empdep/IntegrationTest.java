package com.empdep;

import com.empdep.entity.Department;
import com.empdep.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    private HttpHeaders headersUser;
    private HttpHeaders headersAdmin;

    @BeforeEach
    void setup() {
        headersUser = new HttpHeaders();
        headersUser.setBasicAuth("user", "user");
        headersAdmin = new HttpHeaders();
        headersAdmin.setBasicAuth("admin", "admin");
        headersAdmin.setContentType(MediaType.APPLICATION_JSON);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void testGetDepartmentsAsUser() {
        ResponseEntity<Department[]> resp = rest.exchange(url("/api/departments"), HttpMethod.GET, new HttpEntity<>(headersUser), Department[].class);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertTrue(resp.getBody().length >= 3);
    }

    @Test
    void testCreateDepartmentForbiddenForUser() {
        Department d = new Department(null, "New", "Loc", null);
        HttpEntity<Department> entity = new HttpEntity<>(d, headersUser);
        ResponseEntity<String> resp = rest.postForEntity(url("/api/departments"), entity, String.class);
        assertEquals(HttpStatus.FORBIDDEN, resp.getStatusCode());
    }

    @Test
    void testCreateAndDeleteDepartmentAsAdmin() {
        Department d = new Department(null, "Temp", "Loc", null);
        HttpEntity<Department> entity = new HttpEntity<>(d, headersAdmin);
        ResponseEntity<Department> created = rest.postForEntity(url("/api/departments"), entity, Department.class);
        assertEquals(HttpStatus.OK, created.getStatusCode());
        Long id = created.getBody().getId();
        rest.exchange(url("/api/departments/"+id), HttpMethod.DELETE, new HttpEntity<>(headersAdmin), Void.class);
        ResponseEntity<String> after = rest.exchange(url("/api/departments/"+id), HttpMethod.GET, new HttpEntity<>(headersAdmin), String.class);
        assertEquals(HttpStatus.NOT_FOUND, after.getStatusCode());
    }

    @Test
    void swaggerAvailableWithoutAuth() {
        ResponseEntity<String> resp = rest.getForEntity(url("/swagger-ui.html"), String.class);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertTrue(resp.getBody().contains("Swagger"));
    }
}