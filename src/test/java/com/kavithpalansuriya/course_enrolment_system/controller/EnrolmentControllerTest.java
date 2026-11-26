package com.kavithpalansuriya.course_enrolment_system.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;

@WebMvcTest(EnrolmentController.class)
class EnrolmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnrolmentService enrolmentService;

    @Test
    void returnsAllEnrolmentsAsJson() throws Exception {
        when(enrolmentService.getAllEnrolments()).thenReturn(List.of(
                createEnrolment(1L),
                new Enrolment(2L, createStudent(2L), createModule(11L),
                        LocalDate.of(2026, 2, 1), Enrolment.Status.WAITING)));

        mockMvc.perform(get("/enrolments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].enrolmentId").value(1))
                .andExpect(jsonPath("$[0].student.firstName").value("Chamari"))
                .andExpect(jsonPath("$[1].enrolmentId").value(2))
                .andExpect(jsonPath("$[1].status").value("WAITING"));
    }

    @Test
    void returnsEnrolmentByIdAsJson() throws Exception {
        when(enrolmentService.findEnrolmentById(1L)).thenReturn(Optional.of(createEnrolment(1L)));

        mockMvc.perform(get("/enrolments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolmentId").value(1))
                .andExpect(jsonPath("$.student.studentId").value(1))
                .andExpect(jsonPath("$.student.firstName").value("Chamari"))
                .andExpect(jsonPath("$.module.moduleId").value(10))
                .andExpect(jsonPath("$.module.moduleName").value("Object Oriented Programming"))
                .andExpect(jsonPath("$.enrolmentDate").value("2026-01-15"))
                .andExpect(jsonPath("$.status").value("ENROLLED"));
    }

    @Test
    void returns404WhenEnrolmentIdIsMissing() throws Exception {
        when(enrolmentService.findEnrolmentById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/enrolments/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Enrolment with ID 99 was not found."));
    }

    @Test
    void returns400JsonWhenEnrolmentPathIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/enrolments/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("A path parameter has an invalid format."));
    }

    @Test
    void deletesExistingEnrolmentAndReturns204() throws Exception {
        when(enrolmentService.enrolmentExistsById(1L)).thenReturn(true);

        mockMvc.perform(delete("/enrolments/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(enrolmentService).deleteEnrolmentById(1L);
    }

    @Test
    void returns404WhenDeletingMissingEnrolment() throws Exception {
        when(enrolmentService.enrolmentExistsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/enrolments/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Enrolment with ID 99 was not found."));

        verify(enrolmentService, never()).deleteEnrolmentById(99L);
    }

    @Test
    void enrolsStudentAndReturns201() throws Exception {
        Enrolment enrolment = createEnrolment(3L);
        when(enrolmentService.enrolStudent(1L, 10L)).thenReturn(enrolment);

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enrolmentId").value(3))
                .andExpect(jsonPath("$.student.studentId").value(1))
                .andExpect(jsonPath("$.module.moduleId").value(10))
                .andExpect(jsonPath("$.status").value("ENROLLED"));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    @Test
    void returns400JsonWhenEnrolmentOperationThrowsBadRequestException() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new BadRequestException("Student ID must not be null."));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Student ID must not be null."));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    @Test
    void returns404JsonWhenStudentDoesNotExist() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new NotFoundException("Student with ID 1 was not found."));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with ID 1 was not found."));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    @Test
    void returns404JsonWhenModuleDoesNotExist() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new NotFoundException("Module with ID 10 was not found."));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Module with ID 10 was not found."));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    @Test
    void returns409JsonWhenDuplicateEnrolmentThrowsConflictException() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new ConflictException(
                        "Student with ID 1 is already enrolled in module with ID 10."));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Student with ID 1 is already enrolled in module with ID 10."));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    @Test
    void returnsFallbackMessageWhenConflictExceptionMessageIsNull() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new ConflictException(null));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred."));
    }

    @Test
    void returnsFallbackMessageWhenConflictExceptionMessageIsBlank() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new ConflictException("  "));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred."));
    }

    @Test
    void returns409JsonWhenFullModuleRuleRejectsEnrolment() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new ConflictException("Cannot enrol student because the module is full."));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Cannot enrol student because the module is full."));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    @Test
    void returns500JsonWhenInternalIllegalStateExceptionIsThrown() throws Exception {
        when(enrolmentService.enrolStudent(1L, 10L))
                .thenThrow(new IllegalStateException("Cannot generate another enrolment ID."));

        mockMvc.perform(post("/enrolments/students/1/modules/10"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Cannot generate another enrolment ID."));

        verify(enrolmentService).enrolStudent(1L, 10L);
    }

    private Enrolment createEnrolment(Long enrolmentId) {
        return new Enrolment(
                enrolmentId,
                createStudent(1L),
                createModule(10L),
                LocalDate.of(2026, 1, 15),
                Enrolment.Status.ENROLLED);
    }

    private Student createStudent(Long studentId) {
        return new Student(studentId, "Chamari", "Perera", "chamari.perera@example.com");
    }

    private Module createModule(Long moduleId) {
        return new Module(
                moduleId, "5COSC019C", "Object Oriented Programming", 100, 20);
    }
}
