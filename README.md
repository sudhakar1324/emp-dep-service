# emp-dep-service

Spring Boot REST application managing Employees and Departments.

## Tech stack
- Java 17
- Spring Boot 3.2.4
- Maven
- Spring Data JPA, Spring Security, Lombok, DevTools, H2, Springdoc OpenAPI (Swagger)
- SLF4J

## Running

Build the jar:
```bash
mvn clean package
```

Run locally:
```bash
java -jar target/emp-dep-service-0.0.1-SNAPSHOT.jar
```
app listens on port **1111**.

H2 console at `http://localhost:1111/h2-console` (JDBC URL `jdbc:h2:mem:testdb`).

Swagger UI available at `http://localhost:1111/swagger-ui.html`.

### Security
In-memory users defined in `SecurityConfig`:
- **user/user** (ROLE_USER) — read-only access
- **admin/admin** (ROLE_ADMIN) — full CRUD

Use HTTP Basic auth with the above credentials when calling endpoints.

### Endpoints
- `GET /api/departments` – list departments
- `GET /api/departments/{id}`
- `POST /api/departments` (admin)
- `PUT /api/departments/{id}` (admin)
- `DELETE /api/departments/{id}` (admin)

- `GET /api/employees` – list employees
- `GET /api/employees/{id}`
- `POST /api/employees` (admin)
- `PUT /api/employees/{id}` (admin)
- `DELETE /api/employees/{id}` (admin)

Validation rules enforced on entities. See Swagger spec for parameters.

### Tests & coverage
Run tests with coverage check:
```bash
mvn test
```
JaCoCo enforces minimum 90% instruction coverage.

### Docker
Build image:
```bash
mvn package
docker build -t emp-dep-service .
```
Run container:
```bash
docker run -p 1111:1111 emp-dep-service
```

### Notes
Application seeds three departments and two employees each on startup.

Enjoy exploring the API! (GitHub Copilot generated project)
