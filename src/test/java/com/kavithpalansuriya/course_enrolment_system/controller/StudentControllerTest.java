package com.kavithpalansuriya.course_enrolment_system.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;
import com.kavithpalansuriya.course_enrolment_system.service.StudentService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private EnrolmentService enrolmentService;

    @Test
    void createsStudentAndReturns201() throws Exception {
        Student student = createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com");
        when(studentService.createStudent(any(Student.class))).thenReturn(student);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.firstName").value("Kasun"))
                .andExpect(jsonPath("$.lastName").value("Perera"))
                .andExpect(jsonPath("$.email").value("kasunperera@gmail.com"));

        verify(studentService).createStudent(any(Student.class));
    }

    @Test
    void returns409WhenCreatingStudentWithExistingId() throws Exception {
        Student student = createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com");
        when(studentService.createStudent(any(Student.class)))
                .thenThrow(new ConflictException("A student with ID 1 already exists."));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("A student with ID 1 already exists."));

        verify(studentService).createStudent(any(Student.class));
    }

    @Test
    void returns400WhenCreatingStudentWithoutId() throws Exception {
        String studentWithoutId = """
                {"firstName":"Nethmi","lastName":"Perera","email":"nethmi@gmail.com"}
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentWithoutId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("studentId")));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returns400WhenCreatingStudentWithNullId() throws Exception {
        Student student = createStudent(null, "Nethmi", "Perera", "nethmi@gmail.com");

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("studentId")));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returns400WhenCreatingStudentWithBlankFirstName() throws Exception {
        String invalidStudent = """
                {"studentId":3,"firstName":" ","lastName":"Perera","email":"nethmi@gmail.com"}
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidStudent))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("firstName")));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returns400WhenCreatingStudentWithBlankLastName() throws Exception {
        String invalidStudent = """
                {"studentId":4,"firstName":"Nethmi","lastName":"","email":"nethmi@gmail.com"}
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidStudent))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("lastName")));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returns400WhenCreatingStudentWithInvalidEmail() throws Exception {
        String invalidStudent = """
                {"studentId":5,"firstName":"Nethmi","lastName":"Perera","email":"nethmi-at-gmail"}
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidStudent))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("email")));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returns400JsonWhenStudentRequestBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Request body is missing or contains invalid JSON."));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returns400JsonWhenStudentRequestBodyIsMalformed() throws Exception {
        String malformedStudent = """
                {"studentId":7,"firstName":"Nethmi","lastName":"Perera"
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedStudent))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Request body is missing or contains invalid JSON."));

        verify(studentService, never()).createStudent(any(Student.class));
    }

    @Test
    void returnsAllStudentsAsJson() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(
                createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com"),
                createStudent(2L, "Nethmi", "Fernando", "nethmi.fernando@gmail.com")));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Kasun"))
                .andExpect(jsonPath("$[1].studentId").value(2))
                .andExpect(jsonPath("$[1].firstName").value("Nethmi"));
    }

    @Test
    void searchesStudentsByNameAndReturnsMatches() throws Exception {
        when(studentService.searchStudentsByName("Kasun")).thenReturn(List.of(
                createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com")));

        mockMvc.perform(get("/students/search").param("name", "Kasun"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Kasun"))
                .andExpect(jsonPath("$[0].lastName").value("Perera"));

        verify(studentService).searchStudentsByName("Kasun");
    }

    @Test
    void returnsEmptyArrayWhenNoStudentsMatchSearch() throws Exception {
        when(studentService.searchStudentsByName("NoMatchingStudent")).thenReturn(List.of());

        mockMvc.perform(get("/students/search").param("name", "NoMatchingStudent"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(studentService).searchStudentsByName("NoMatchingStudent");
    }

    @Test
    void returns400WhenStudentSearchNameIsMissing() throws Exception {
        mockMvc.perform(get("/students/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Search name must not be blank."));
    }

    @Test
    void returns400WhenStudentSearchNameIsBlank() throws Exception {
        mockMvc.perform(get("/students/search").param("name", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Search name must not be blank."));
    }

    @Test
    void returnsStudentSummaryWithTotalCount() throws Exception {
        when(studentService.getTotalStudentCount()).thenReturn(5L);

        mockMvc.perform(get("/students/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(5));

        verify(studentService).getTotalStudentCount();
    }

    @Test
    void returnsStudentSummaryWhenThereAreNoStudents() throws Exception {
        when(studentService.getTotalStudentCount()).thenReturn(0L);

        mockMvc.perform(get("/students/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(0));
    }

    @Test
    void returnsStudentByIdAsJson() throws Exception {
        when(studentService.findStudentById(1L)).thenReturn(
                Optional.of(createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com")));

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.firstName").value("Kasun"))
                .andExpect(jsonPath("$.lastName").value("Perera"))
                .andExpect(jsonPath("$.email").value("kasunperera@gmail.com"));
    }

    @Test
    void returns400JsonWhenStudentPathIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("A path parameter has an invalid format."));
    }

    @Test
    void returnsStudentEnrolmentsAsJson() throws Exception {
        Enrolment enrolment = createEnrolment();
        when(enrolmentService.getEnrolmentsByStudentId(1L)).thenReturn(List.of(enrolment));

        mockMvc.perform(get("/students/1/enrolments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].enrolmentId").value(10))
                .andExpect(jsonPath("$[0].student.firstName").value("Kasun"))
                .andExpect(jsonPath("$[0].student.lastName").value("Perera"))
                .andExpect(jsonPath("$[0].module.moduleCode").value("5COSC019C"))
                .andExpect(jsonPath("$[0].enrolmentDate").value("2026-01-15"))
                .andExpect(jsonPath("$[0].status").value("ENROLLED"));

        verify(enrolmentService).getEnrolmentsByStudentId(1L);
    }

    @Test
    void returnsEmptyArrayWhenStudentHasNoEnrolments() throws Exception {
        when(enrolmentService.getEnrolmentsByStudentId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/students/1/enrolments"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(enrolmentService).getEnrolmentsByStudentId(1L);
    }

    @Test
    void returns404WhenStudentHasNoRecord() throws Exception {
        when(enrolmentService.getEnrolmentsByStudentId(99L))
                .thenThrow(new NotFoundException("Student with ID 99 was not found."));

        mockMvc.perform(get("/students/99/enrolments"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 99 was not found."));

        verify(enrolmentService).getEnrolmentsByStudentId(99L);
    }

    @Test
    void returnsStudentEnrolmentHistoryAsJson() throws Exception {
        EnrolmentHistory history = new EnrolmentHistory(
                20L,
                10L,
                1L,
                5L,
                "5COSC019C",
                "Object Oriented Programming",
                EnrolmentHistory.EventType.CREATED,
                Enrolment.Status.ENROLLED,
                LocalDateTime.of(2026, 1, 15, 9, 30));
        when(enrolmentService.getEnrolmentHistoryByStudentId(1L)).thenReturn(List.of(history));

        mockMvc.perform(get("/students/1/enrolment-history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].historyId").value(20))
                .andExpect(jsonPath("$[0].enrolmentId").value(10))
                .andExpect(jsonPath("$[0].studentId").value(1))
                .andExpect(jsonPath("$[0].moduleId").value(5))
                .andExpect(jsonPath("$[0].moduleCode").value("5COSC019C"))
                .andExpect(jsonPath("$[0].moduleName").value("Object Oriented Programming"))
                .andExpect(jsonPath("$[0].eventType").value("CREATED"))
                .andExpect(jsonPath("$[0].enrolmentStatus").value("ENROLLED"))
                .andExpect(jsonPath("$[0].eventTimestamp").value("2026-01-15T09:30:00"));

        verify(enrolmentService).getEnrolmentHistoryByStudentId(1L);
    }

    @Test
    void returnsEmptyArrayWhenStudentHasNoEnrolmentHistory() throws Exception {
        when(enrolmentService.getEnrolmentHistoryByStudentId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/students/1/enrolment-history"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(enrolmentService).getEnrolmentHistoryByStudentId(1L);
    }

    @Test
    void returns404WhenStudentHasNoEnrolmentHistoryRecord() throws Exception {
        when(enrolmentService.getEnrolmentHistoryByStudentId(99L))
                .thenThrow(new NotFoundException("Student with ID 99 was not found."));

        mockMvc.perform(get("/students/99/enrolment-history"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 99 was not found."));

        verify(enrolmentService).getEnrolmentHistoryByStudentId(99L);
    }

    @Test
    void returns404WhenStudentIdIsMissing() throws Exception {
        when(studentService.findStudentById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 99 was not found."));
    }

    @Test
    void updatesExistingStudentAndReturns200() throws Exception {
        Student updatedStudent = createStudent(1L, "Kasun", "Perera", "kasun.updated@gmail.com");
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updatedStudent);

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.email").value("kasun.updated@gmail.com"));

        verify(studentService).updateStudent(eq(1L), any(Student.class));
    }

    @Test
    void returns404WhenUpdatingMissingStudentEvenWhenBodyIdDiffers() throws Exception {
        Student student = createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com");
        when(studentService.updateStudent(eq(99L), any(Student.class)))
                .thenThrow(new NotFoundException("Student with ID 99 was not found."));

        mockMvc.perform(put("/students/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 99 was not found."));

        verify(studentService).updateStudent(eq(99L), any(Student.class));
    }

    @Test
    void returns400WhenUpdateBodyIdDoesNotMatchUrlId() throws Exception {
        Student student = createStudent(2L, "Kasun", "Perera", "kasunperera@gmail.com");
        when(studentService.updateStudent(eq(1L), any(Student.class)))
                .thenThrow(new BadRequestException("The student ID in the body must match the URL ID."));

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("The student ID in the body must match the URL ID."));

        verify(studentService).updateStudent(eq(1L), any(Student.class));
    }

    @Test
    void deletesExistingStudentAndReturns204() throws Exception {
        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(studentService).deleteStudentById(1L);
    }

    @Test
    void returns404WhenDeletingMissingStudent() throws Exception {
        doThrow(new NotFoundException("Student with ID 99 was not found."))
                .when(studentService).deleteStudentById(99L);

        mockMvc.perform(delete("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 99 was not found."));

        verify(studentService).deleteStudentById(99L);
    }

    private Student createStudent(Long studentId, String firstName, String lastName, String email) {
        return new Student(studentId, firstName, lastName, email);
    }

    private Enrolment createEnrolment() {
        return new Enrolment(
                10L,
                createStudent(1L, "Kasun", "Perera", "kasunperera@gmail.com"),
                new Module(5L, "5COSC019C", "Object Oriented Programming", 100, 20),
                LocalDate.of(2026, 1, 15),
                Enrolment.Status.ENROLLED);
    }
}
