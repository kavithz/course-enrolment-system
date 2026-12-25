# Course Enrolment System

**Author:** Kavith Palansuriya  
**UoW Student ID:** w2149655

A Spring Boot REST API for managing students, modules, lecturers and enrolments, with assessment mark calculations.

**Coursework:** 5COSC019C Object Oriented Programming  
**Domain:** Domain 5 – Course Enrolment  
**Variant:** Variant B – Waiting list when a module is full  
**Personal extension:** F9 – Enrolment History

## 1. Prerequisites and Technologies (T1)

- Java JDK 25.
- A Java IDE that supports Maven and Java 25, or a terminal.
- The Maven Wrapper is included and downloads Maven 3.10.1; a separate Maven installation is not required.
- Spring Boot 4.2.0.
- Spring Web MVC and Jakarta Bean Validation.
- Springdoc OpenAPI 3.2.1 for Swagger UI and OpenAPI documentation.
- Spring Boot testing dependencies for JUnit, Mockito, AssertJ and Spring MVC tests.

## 2. Run and Stop the Application (T1)

Open the project root (the folder containing `pom.xml`) in your IDE. The application entry point is `src/main/java/com/kavithpalansuriya/course_enrolment_system/CourseEnrolmentSystemApplication.java`. Use the IDE's Run and Stop controls for this class.

To run from a terminal, use the Maven Wrapper from the project root.

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Windows Command Prompt:

```bat
mvnw.cmd spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Press `Ctrl+C` to stop the application.

- Application: [http://localhost:8080](http://localhost:8080)
- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI documentation: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## 3. Run Tests (T10)

Run from the project root.

macOS/Linux:

```bash
./mvnw test
```

Windows Command Prompt:

```bat
mvnw.cmd test
```

Windows PowerShell:

```powershell
.\mvnw.cmd test
```

## 4. Main Features (F1–F9)

- **F1–F2:** Create, list, retrieve, update and delete students, modules and lecturers.
- **F3:** Load at least five students, modules, lecturers and enrolments at startup.
- **F4:** Return a 404 response with a message when a requested record does not exist.
- **F5:** Retrieve a student's enrolments.
- **F6:** Check that the student and module exist, prevent duplicate enrolments, and apply the module-capacity rule.
- **F7:** Apply the configured full-module rule; Variant B adds the student to the waiting list.
- **F8:** Search student, module and lecturer records, and return summary counts.
- **F9:** Record and retrieve enrolment history.
- **T4:** Use an assessment hierarchy (`Assessment`, `Exam`, `Coursework` and `Presentation`) for weighted-mark calculations.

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

### Assessments

| Method | Path | Description |
|---|---|---|
| `POST` | `/assessments/calculate` | Calculate a weighted mark for an Exam, Coursework or Presentation. |

## 6. Enrolment Rules (F6–F7)

- Each module has its own capacity. The sample modules are created with a capacity of 100.
- Only enrolments with `ENROLLED` status count towards module capacity.
- A student cannot enrol in the same module more than once, including when their existing enrolment has `WAITING` status. A duplicate request returns HTTP 409 Conflict.
- The `enrolment.full-module-rule` property in `application.properties` is set to `waiting-list`. When a module is full, this creates a `WAITING` enrolment. The alternative value `reject` rejects the enrolment with HTTP 409 Conflict.
- A request for a student or module that does not exist returns HTTP 404 Not Found.
- Waiting status is stored on the enrolment. The API does not provide a queue position or automatically promote waiting students.

## 7. F9 Personal Extension – Enrolment History

The enrolment history stores a snapshot of enrolment details and records these event types:

- `CREATED` when an enrolment is successfully created.
- `DELETED` before an existing enrolment is deleted.

Use `GET /students/{studentId}/enrolment-history` to retrieve a student's history. The endpoint returns an empty list when the student exists but has no history; it returns HTTP 404 if the student does not exist.

## 8. Project Architecture (T2–T9)

The Java source is organised under `src/main/java/com/kavithpalansuriya/course_enrolment_system`:

- **T2:** Controllers handle HTTP requests, services handle application logic, and repositories handle storage.
- **T3:** Model classes use private fields, constructors and getters/setters.
- **T4:** Assessment classes use inheritance and weighted-mark methods.
- **T5:** Dependencies are passed through constructors.
- **T6:** Repository interfaces have in-memory implementations.
- **T7:** Custom exceptions and a global REST exception handler return error responses.
- **T8:** `EnrolmentRuleConfiguration` selects the full-module rule from `application.properties`.
- **T9:** Controller endpoints have summaries for Swagger UI.

### UML diagrams (T11)

- [Domain model](UML%20%28draw.io%29%20/CourseEnrolmentDomainModel.drawio)
- [Core architecture](UML%20%28draw.io%29%20/CourseEnrolmentCoreArchitecture.drawio)
- [Configuration and exceptions](UML%20%28draw.io%29%20/CourseEnrolmentConfigurationAndExceptions.drawio)

## 9. Sample Data (F3)

At startup, `SampleDataLoader` ensures there are at least five students, five modules, five lecturers and five enrolments. It adds records only when a category has fewer than five.

## 10. Data Storage (T6)

The in-memory repositories store students, modules, lecturers, enrolments and enrolment history in Java `HashMap` instances. Data is not persisted to a database or file. All records are cleared when the application restarts, after which the sample data loader runs again.

For version-control history and dated development notes, see [DEVLOG.md](DEVLOG.md) and the repository history (T12). The AI-use declaration is in [AI_USAGE.md](AI_USAGE.md).
