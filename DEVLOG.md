# Development Log

**UoW Student ID:** w2149655

## Development Timeline

This log records the development activities carried out for the Course Enrolment System, including project setup, implementation, testing and documentation.

This project is developed as part of the **5COSC019C Object Oriented Programming** coursework, focusing on **Domain 5 – Course Enrolment** and implementing **Variant B – Waiting List When Full**.

## Completed Work

### 2026-11-23 — Project Setup and Domain Modelling

- Initialized the Spring Boot project and established the Java package structure.
- Developed the core `Student`, `Module`, `Lecturer` and `Enrolment` domain classes using encapsulation.
- Defined the initial relationships between students, modules and enrolments.
- Established the foundational object-oriented model for the course enrolment system.

### 2026-11-24 — Assessment Hierarchy and Data Access

- Implemented the abstract `Assessment` parent class and the `Exam`, `Coursework` and `Presentation` subclasses.
- Added weighted-mark calculation and input validation through method overriding.
- Developed repository interfaces and in-memory implementations using Java `HashMap` collections.
- Added unit tests covering assessment calculations, validation and repository operations.

### 2026-11-24 — Service Layer and Business Logic

- Developed service classes to separate business logic from data access operations.
- Applied constructor-based dependency injection to manage repository dependencies.
- Implemented enrolment validation, including duplicate-enrolment prevention and module-capacity checks.
- Introduced the switchable full-module rule configuration to support Variant B waiting-list behaviour and the alternative rejection rule.

### 2026-11-24 — REST API and Application Integration

- Developed REST controllers for students, modules, lecturers and enrolments.
- Implemented CRUD operations and the student-to-enrolment relationship endpoint.
- Added case-insensitive search and summary endpoints using Java Streams.
- Implemented startup sample-data loading, ensuring at least five records for each main entity type.

### 2026-11-24 — Enrolment History Personal Extension

- Developed the `EnrolmentHistory` model and its in-memory repository to maintain enrolment event records.
- Integrated `CREATED` and `DELETED` event recording into the enrolment service.
- Implemented `GET /students/{studentId}/enrolment-history` to retrieve a student's enrolment history.
- Added repository, service and controller tests covering event recording, retrieval, ordering and error handling.

### 2026-11-24 — Testing and Initial Documentation

- Completed a full Maven test run with no failures or errors.
- Performed live API verification of sample data, enrolment history creation and deletion, and error responses.
- Verified that the temporary enrolment used during testing did not affect the original sample enrolments.
- Created and reviewed `README.md` to document the system architecture, API endpoints, business rules and execution instructions.

### 2026-11-25 — API Documentation and Error Handling

- Added the Springdoc OpenAPI dependency to provide Swagger UI and OpenAPI documentation.
- Verified that the Swagger UI and OpenAPI documentation endpoints were accessible.
- Reviewed and strengthened global exception handling for invalid request bodies, incorrect path parameters and validation errors.
- Completed a full Maven test run with no failures or errors.

### 2026-11-25 — UML Diagrams and Project Documentation

- Prepared the domain model UML diagram showing the main domain classes and assessment inheritance hierarchy.
- Prepared the core architecture UML diagram showing controller, service and repository relationships.
- Prepared the configuration and exception-handling UML diagram showing the switchable enrolment rules and exception structure.

## Planned Development Work — Not Yet Completed

The following activities are proposed future work and will only be recorded as completed after they have actually been carried out.

- **26–28 November 2026 — Coursework Requirements Review:** Review the implementation against the coursework specification and identify any remaining requirements.
- **29 November–2 December 2026 — Testing and Quality Assurance:** Review edge cases, carry out additional tests where required and perform regression testing.
- **3–6 December 2026 — Documentation and Report Preparation:** Review the project documentation, prepare the UML diagrams for the report and develop the coursework report.
- **7–10 December 2026 — Demonstration and Viva Preparation:** Prepare the application demonstration, review the implemented features and practise explaining the design decisions.
