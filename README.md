# Course Enrolment System

**UoW Student ID:** w2149655

A Spring Boot REST API for managing students, modules, lecturers and course enrolments.

**Coursework:** 5COSC019C Object Oriented Programming  
**Domain:** Domain 5 – Course Enrolment  
**Variant:** Variant B – Waiting List When Full

## 1. Requirements

- Java 21 (configured in `pom.xml`).
- Maven Wrapper is included. It downloads and uses Maven 3.10.1.
- Spring Boot 4.2.0.
- API documentation uses `springdoc-openapi-starter-webmvc-ui` 3.2.1.

## 2. Run the Application

From the project root, run:

```bash
./mvnw spring-boot:run
```

- Application: [http://localhost:8080](http://localhost:8080)
- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI documentation: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## 3. Run Tests

```bash
./mvnw test
```

## 4. Main Features

- Create, retrieve, search, update and delete students, modules and lecturers.
- Create and retrieve course enrolments, and delete an enrolment.
- Prevent a student from enrolling more than once in the same module.
- Check module capacity using the number of enrolments with `ENROLLED` status.
- Apply Variant B waiting-list behaviour when a module is full.
- Search student, module and lecturer records, and return summary counts.
- Record enrolment history when enrolments are created or deleted.
- Model an assessment hierarchy (`Assessment`, `Exam`, `Coursework` and `Presentation`) with weighted-mark calculations.

## 5. API Endpoints

Search endpoints require a non-blank `name` query parameter.

### Students

| Method | Path | Description |
|---|---|---|
| `POST` | `/students` | Create a student. The request body must include a student ID. |
| `GET` | `/students` | Get all students. |
| `GET` | `/students/search?name={name}` | Search student first and last names, ignoring case. |
| `GET` | `/students/summary` | Get the total number of students. |
| `GET` | `/students/{id}` | Get a student by ID. |
| `GET` | `/students/{studentId}/enrolments` | Get a student's enrolments. |
| `GET` | `/students/{studentId}/enrolment-history` | Get a student's enrolment history. |
| `PUT` | `/students/{id}` | Update a student. The body ID must match the path ID. |
| `DELETE` | `/students/{id}` | Delete a student. |

### Modules

| Method | Path | Description |
|---|---|---|
| `POST` | `/modules` | Create a module. The request body must include a module ID. |
| `GET` | `/modules` | Get all modules. |
| `GET` | `/modules/search?name={name}` | Search module names and codes, ignoring case. |
| `GET` | `/modules/summary` | Get the total number of modules. |
| `GET` | `/modules/{id}` | Get a module by ID. |
| `PUT` | `/modules/{id}` | Update a module. The body ID must match the path ID. |
| `DELETE` | `/modules/{id}` | Delete a module. |

### Lecturers

| Method | Path | Description |
|---|---|---|
| `POST` | `/lecturers` | Create a lecturer. The request body must include a lecturer ID. |
| `GET` | `/lecturers` | Get all lecturers. |
| `GET` | `/lecturers/search?name={name}` | Search lecturer first names, last names and departments, ignoring case. |
| `GET` | `/lecturers/summary` | Get the total number of lecturers. |
| `GET` | `/lecturers/{id}` | Get a lecturer by ID. |
| `PUT` | `/lecturers/{id}` | Update a lecturer. The body ID must match the path ID. |
| `DELETE` | `/lecturers/{id}` | Delete a lecturer. |

### Enrolments

| Method | Path | Description |
|---|---|---|
| `POST` | `/enrolments/students/{studentId}/modules/{moduleId}` | Enrol a student on a module. |
| `GET` | `/enrolments` | Get all current enrolments. |
| `GET` | `/enrolments/{id}` | Get an enrolment by ID. |
| `DELETE` | `/enrolments/{id}` | Delete an enrolment and record a history event. |

## 6. Enrolment Rules

- A student cannot enrol in the same module more than once, including when their existing enrolment has `WAITING` status. A duplicate request returns HTTP 409 Conflict.
- Only enrolments with `ENROLLED` status count towards a module's capacity. When capacity is reached, the configured full-module rule is used.
- The `enrolment.full-module-rule` property in `application.properties` is set to `waiting-list`. This creates a `WAITING` enrolment when a module is full. The alternative value `reject` rejects the enrolment with HTTP 409 Conflict.
- A request for a student or module that does not exist returns HTTP 404 Not Found.
- Waiting status is stored on the enrolment. The API does not provide a queue position or automatically promote waiting students.

## 7. Personal Extension – Enrolment History

The enrolment history stores a snapshot of enrolment details and records these event types:

- `CREATED` when an enrolment is successfully created.
- `DELETED` before an existing enrolment is deleted.

Use `GET /students/{studentId}/enrolment-history` to retrieve a student's history. The endpoint returns an empty list when the student exists but has no history; it returns HTTP 404 if the student does not exist.

## 8. Project Architecture

The Java source is organised under `src/main/java/com/kavithpalansuriya/course_enrolment_system`:

- **Model:** Domain classes for students, modules, lecturers, enrolments, history and assessments.
- **Repository:** Storage interfaces and in-memory implementations.
- **Service:** Application operations, searching, summaries, enrolment validation and history recording. The `service/rule` package contains the full-module rule and its implementations.
- **Controller:** REST endpoints that handle HTTP requests and responses.
- **Config:** Selects the full-module rule and loads sample data at startup.
- **Exception:** Custom exceptions and a global REST exception handler for error responses.

## 9. Sample Data

At startup, `SampleDataLoader` runs as a Spring application runner. It ensures there are at least five students, five modules, five lecturers and five enrolments, adding records only when a category has fewer than five.

## 10. Data Storage

The in-memory repository implementations store students, modules, lecturers, enrolments and enrolment history in Java `HashMap` instances. Data is not persisted to a database or file. All records are cleared when the application restarts, after which the sample data loader runs again.
