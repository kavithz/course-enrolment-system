# Course Enrolment System

## Project Overview

The Course Enrolment System is a Spring Boot REST API for managing students, modules, lecturers and student enrolments. It supports searching and summaries for the main records, applies module-capacity rules during enrolment, and keeps an in-memory history of enrolment events.

## Coursework Domain and Variant

- **Domain 5 – Course Enrolment**
- **Variant B – Waiting list when full**

## Personal Extension

The Enrolment History System records a snapshot when an enrolment is created or deleted:

- `CREATED` is recorded after an enrolment is successfully saved.
- `DELETED` is recorded before an existing enrolment is removed.

Retrieve a student's history with `GET /students/{studentId}/enrolment-history`. The endpoint returns the student's history as a JSON array, including an empty array when the student has no events. It returns 404 when the student does not exist.

## Technologies Used

- Java 21
- Spring Boot 4.2.0 and Spring Web MVC
- Maven Wrapper using Maven 3.10.1
- Swagger/OpenAPI annotations 2.2.31
- JUnit 5, Mockito, AssertJ and Spring MVC test support (test dependency versions are managed by Spring Boot)

## Running the Application

Install a Java 21 JDK, then run these commands from the project root:

```bash
./mvnw spring-boot:run
```

Run the test suite with:

```bash
./mvnw test
```

## API Endpoints

### Students

| Method | Path | Description |
|---|---|---|
| `POST` | `/students` | Create a student. The request must include a student ID. |
| `GET` | `/students` | List all students. |
| `GET` | `/students/search?name={name}` | Search first and last names, without case sensitivity. |
| `GET` | `/students/summary` | Return the total student count. |
| `GET` | `/students/{id}` | Find a student by ID. |
| `GET` | `/students/{studentId}/enrolments` | List a student's current enrolments. |
| `GET` | `/students/{studentId}/enrolment-history` | List a student's enrolment history. |
| `PUT` | `/students/{id}` | Update a student; the body ID must match the path ID. |
| `DELETE` | `/students/{id}` | Delete a student. |

### Modules

| Method | Path | Description |
|---|---|---|
| `POST` | `/modules` | Create a module. The request must include a module ID. |
| `GET` | `/modules` | List all modules. |
| `GET` | `/modules/search?name={name}` | Search module names and codes, without case sensitivity. |
| `GET` | `/modules/summary` | Return the total module count. |
| `GET` | `/modules/{id}` | Find a module by ID. |
| `PUT` | `/modules/{id}` | Update a module; the body ID must match the path ID. |
| `DELETE` | `/modules/{id}` | Delete a module. |

### Lecturers

| Method | Path | Description |
|---|---|---|
| `POST` | `/lecturers` | Create a lecturer. The request must include a lecturer ID. |
| `GET` | `/lecturers` | List all lecturers. |
| `GET` | `/lecturers/search?name={name}` | Search first names, last names and departments, without case sensitivity. |
| `GET` | `/lecturers/summary` | Return the total lecturer count. |
| `GET` | `/lecturers/{id}` | Find a lecturer by ID. |
| `PUT` | `/lecturers/{id}` | Update a lecturer; the body ID must match the path ID. |
| `DELETE` | `/lecturers/{id}` | Delete a lecturer. |

### Enrolments

| Method | Path | Description |
|---|---|---|
| `POST` | `/enrolments/students/{studentId}/modules/{moduleId}` | Enrol a student on a module. |
| `GET` | `/enrolments` | List all current enrolments. |
| `GET` | `/enrolments/{id}` | Find an enrolment by ID. |
| `DELETE` | `/enrolments/{id}` | Delete an enrolment and record its history event. |

## Business Rules

- A student cannot have more than one enrolment for the same module. This check also applies when the existing enrolment has `WAITING` status.
- Only enrolments with `ENROLLED` status count toward a module's capacity.
- The configured default is `enrolment.full-module-rule=waiting-list`. When a module is full, a new enrolment is saved with `WAITING` status.
- The code also supports a `reject` full-module rule, which rejects a full-module enrolment instead. The rule is selected in `EnrolmentRuleConfiguration`.
- Enrolment requests for a missing student or module return 404. Duplicate requests return 400.
- The waiting-list status is recorded on the enrolment; the API does not expose a queue position or automatic promotion process.

## Project Architecture

The Java source is under `src/main/java/com/kavithpalansuriya/course_enrolment_system`:

- **`model`** contains the domain objects, including `Student`, `Module`, `Lecturer`, `Enrolment` and `EnrolmentHistory`.
- **`controller`** maps HTTP requests to service calls and builds HTTP responses.
- **`service`** contains record operations, search and summary logic, enrolment validation and history handling.
- **`service/rule`** contains the full-module rule interface and its waiting-list and rejection implementations.
- **`repository`** defines storage interfaces and their in-memory implementations.
- **`config`** selects the full-module rule and loads sample data at application startup.

## Sample Data

At startup, `SampleDataLoader` ensures there are at least five students, five modules, five lecturers and five enrolments. The sample records use fictional names and module details, including students such as Kasun Perera and Nethmi Fernando and modules such as Object Oriented Programming and Database Systems.

## Testing

Tests use JUnit 5, Mockito, AssertJ and Spring's test support. Service and repository tests cover business logic and in-memory behavior. Controller tests use `@WebMvcTest` and MockMvc to check HTTP requests and responses. Configuration and sample-data tests use `@SpringBootTest`.

Run all tests with `./mvnw test`. No test count or result is stated here.

## Data Storage

The repositories store students, modules, lecturers, enrolments and history in in-memory `HashMap` instances. The data is not written to a database or file. All records, including enrolment history and user-created data, are cleared when the application restarts; the startup sample data is then loaded again.
