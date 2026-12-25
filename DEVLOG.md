# Development Log

**Author:** Kavith Palansuriya
**UoW Student ID:** w2149655

## Development Timeline


### 2026-11-23 — Project setup and domain models

- Set up the Spring Boot project and added the Student, Module, Lecturer and Enrolment models.

### 2026-11-24 — Assessment models

- Added the Assessment, Exam, Coursework and Presentation classes.
- Added weighted-mark tests.

### 2026-11-26 — Application features

- Added in-memory repositories, services, enrolment history and configurable rules for full modules.
- Added student, module, lecturer and enrolment REST endpoints, with search, summaries, validation and error handling.
- Added sample data, tests, Swagger/OpenAPI documentation and UML diagrams.

### 2026-11-30 — Available test results

- The available Maven Surefire reports show 260 tests, with 0 failures, 0 errors and 0 skipped.

### 2026-12-11 — Further implementation updates

- Moved duplicate-ID and missing-record handling for student, module and lecturer operations into services; moved missing-enrolment deletion handling into `EnrolmentService`.
- Added the assessment calculation service and endpoint, with tests.
- Prevented reuse of deleted enrolment IDs and ordered history events chronologically.
- Updated the UML diagrams.

### 2026-12-15 — Java version and code comments

- Updated the Maven configuration and README to use Java 25.
- Added comments to production Java files to explain key code blocks and concepts.
- Committed as `540a9a5`.
