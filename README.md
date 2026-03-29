# Employee Management APIs

Spring Boot REST API for Employee Management (CRUD operations).

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring Data JPA
- MySQL
- Lombok
- JUnit 5 + Mockito

## Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

## API Endpoints

| Method | Endpoint            | Description        |
| ------ | ------------------- | ------------------ |
| POST   | /api/employees      | Create employee    |
| GET    | /api/employees/{id} | Get employee by ID |
| GET    | /api/employees      | Get all employees  |
| PUT    | /api/employees/{id} | Update employee    |
| DELETE | /api/employees/{id} | Delete employee    |
