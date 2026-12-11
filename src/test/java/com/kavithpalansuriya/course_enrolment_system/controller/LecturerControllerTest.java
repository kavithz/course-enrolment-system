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
import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;
import com.kavithpalansuriya.course_enrolment_system.service.LecturerService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(LecturerController.class)
class LecturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LecturerService lecturerService;

    @Test
    void createsLecturerAndReturns201() throws Exception {
        Lecturer lecturer = createLecturer(1L);
        when(lecturerService.createLecturer(any(Lecturer.class))).thenReturn(lecturer);

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lecturer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lecturerId").value(1))
                .andExpect(jsonPath("$.firstName").value("Anushka"))
                .andExpect(jsonPath("$.lastName").value("Wijesinghe"))
                .andExpect(jsonPath("$.email").value("anushka.wijesinghe@example.com"))
                .andExpect(jsonPath("$.department").value("Computing"));

        verify(lecturerService).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns409WhenCreatingLecturerWithExistingId() throws Exception {
        Lecturer lecturer = createLecturer(1L);
        when(lecturerService.createLecturer(any(Lecturer.class)))
                .thenThrow(new ConflictException("A lecturer with ID 1 already exists."));

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lecturer)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("A lecturer with ID 1 already exists."));

        verify(lecturerService).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns400WhenCreatingLecturerWithoutId() throws Exception {
        String lecturerWithoutId = """
                {"firstName":"Anushka","lastName":"Wijesinghe","email":"anushka@gmail.com","department":"Computing"}
                """;

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lecturerWithoutId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("lecturerId")));

        verify(lecturerService, never()).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns400WhenCreatingLecturerWithNullId() throws Exception {
        String lecturerWithNullId = """
                {"lecturerId":null,"firstName":"Anushka","lastName":"Wijesinghe","email":"anushka@gmail.com","department":"Computing"}
                """;

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lecturerWithNullId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("lecturerId")));

        verify(lecturerService, never()).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns400WhenCreatingLecturerWithBlankFirstName() throws Exception {
        String invalidLecturer = """
                {"lecturerId":3,"firstName":" ","lastName":"Wijesinghe","email":"anushka@gmail.com","department":"Computing"}
                """;

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidLecturer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("firstName")));

        verify(lecturerService, never()).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns400WhenCreatingLecturerWithBlankLastName() throws Exception {
        String invalidLecturer = """
                {"lecturerId":4,"firstName":"Anushka","lastName":"","email":"anushka@gmail.com","department":"Computing"}
                """;

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidLecturer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("lastName")));

        verify(lecturerService, never()).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns400WhenCreatingLecturerWithInvalidEmail() throws Exception {
        String invalidLecturer = """
                {"lecturerId":5,"firstName":"Anushka","lastName":"Wijesinghe","email":"anushka-at-gmail","department":"Computing"}
                """;

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidLecturer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("email")));

        verify(lecturerService, never()).createLecturer(any(Lecturer.class));
    }

    @Test
    void returns400WhenCreatingLecturerWithBlankDepartment() throws Exception {
        String invalidLecturer = """
                {"lecturerId":6,"firstName":"Anushka","lastName":"Wijesinghe","email":"anushka@gmail.com","department":" "}
                """;

        mockMvc.perform(post("/lecturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidLecturer))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("department")));

        verify(lecturerService, never()).createLecturer(any(Lecturer.class));
    }

    @Test
    void returnsAllLecturersAsJson() throws Exception {
        when(lecturerService.getAllLecturers()).thenReturn(List.of(
                createLecturer(1L),
                new Lecturer(2L, "Nimali", "Silva", "nimali.silva@example.com", "Engineering")));

        mockMvc.perform(get("/lecturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lecturerId").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Anushka"))
                .andExpect(jsonPath("$[1].lecturerId").value(2))
                .andExpect(jsonPath("$[1].department").value("Engineering"));
    }

    @Test
    void searchesLecturersByNameAndReturnsMatches() throws Exception {
        Lecturer anushka = new Lecturer(
                1L, "Anushka", "Wijesinghe", "anushka.wijesinghe@gmail.com", "Computing");
        when(lecturerService.searchLecturersByName("Anushka")).thenReturn(List.of(anushka));

        mockMvc.perform(get("/lecturers/search").param("name", "Anushka"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lecturerId").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Anushka"))
                .andExpect(jsonPath("$[0].lastName").value("Wijesinghe"))
                .andExpect(jsonPath("$[0].department").value("Computing"));

        verify(lecturerService).searchLecturersByName("Anushka");
    }

    @Test
    void returnsEmptyArrayWhenNoLecturersMatchSearch() throws Exception {
        when(lecturerService.searchLecturersByName("History")).thenReturn(List.of());

        mockMvc.perform(get("/lecturers/search").param("name", "History"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void returns400WhenLecturerSearchNameIsMissing() throws Exception {
        mockMvc.perform(get("/lecturers/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Search name must not be blank."));
    }

    @Test
    void returns400WhenLecturerSearchNameIsBlank() throws Exception {
        mockMvc.perform(get("/lecturers/search").param("name", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Search name must not be blank."));
    }

    @Test
    void returnsLecturerSummaryWithTotalCount() throws Exception {
        when(lecturerService.getTotalLecturerCount()).thenReturn(5L);

        mockMvc.perform(get("/lecturers/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLecturers").value(5));

        verify(lecturerService).getTotalLecturerCount();
    }

    @Test
    void returnsLecturerSummaryWhenThereAreNoLecturers() throws Exception {
        when(lecturerService.getTotalLecturerCount()).thenReturn(0L);

        mockMvc.perform(get("/lecturers/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLecturers").value(0));
    }

    @Test
    void returnsLecturerByIdAsJson() throws Exception {
        when(lecturerService.findLecturerById(1L)).thenReturn(Optional.of(createLecturer(1L)));

        mockMvc.perform(get("/lecturers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lecturerId").value(1))
                .andExpect(jsonPath("$.firstName").value("Anushka"))
                .andExpect(jsonPath("$.lastName").value("Wijesinghe"))
                .andExpect(jsonPath("$.email").value("anushka.wijesinghe@example.com"))
                .andExpect(jsonPath("$.department").value("Computing"));
    }

    @Test
    void returns404WhenLecturerIdIsMissing() throws Exception {
        when(lecturerService.findLecturerById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/lecturers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Lecturer with ID 99 was not found."));
    }

    @Test
    void returns400JsonWhenLecturerPathIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/lecturers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("A path parameter has an invalid format."));
    }

    @Test
    void updatesExistingLecturerAndReturns200() throws Exception {
        Lecturer updatedLecturer = new Lecturer(
                1L, "Anushka", "Wijesinghe", "anushka.updated@example.com", "Computing");
        when(lecturerService.updateLecturer(eq(1L), any(Lecturer.class))).thenReturn(updatedLecturer);

        mockMvc.perform(put("/lecturers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedLecturer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lecturerId").value(1))
                .andExpect(jsonPath("$.email").value("anushka.updated@example.com"));

        verify(lecturerService).updateLecturer(eq(1L), any(Lecturer.class));
    }

    @Test
    void returns404WhenUpdatingMissingLecturerEvenWhenBodyIdDiffers() throws Exception {
        when(lecturerService.updateLecturer(eq(99L), any(Lecturer.class)))
                .thenThrow(new NotFoundException("Lecturer with ID 99 was not found."));

        mockMvc.perform(put("/lecturers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createLecturer(1L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Lecturer with ID 99 was not found."));

        verify(lecturerService).updateLecturer(eq(99L), any(Lecturer.class));
    }

    @Test
    void returns400AndDoesNotSaveWhenUpdateBodyIdDoesNotMatchUrlId() throws Exception {
        when(lecturerService.updateLecturer(eq(1L), any(Lecturer.class)))
                .thenThrow(new BadRequestException("The lecturer ID in the body must match the URL ID."));

        mockMvc.perform(put("/lecturers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createLecturer(2L))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("The lecturer ID in the body must match the URL ID."));

        verify(lecturerService).updateLecturer(eq(1L), any(Lecturer.class));
    }

    @Test
    void deletesExistingLecturerAndReturns204() throws Exception {
        mockMvc.perform(delete("/lecturers/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(lecturerService).deleteLecturerById(1L);
    }

    @Test
    void returns404WhenDeletingMissingLecturer() throws Exception {
        doThrow(new NotFoundException("Lecturer with ID 99 was not found."))
                .when(lecturerService).deleteLecturerById(99L);

        mockMvc.perform(delete("/lecturers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Lecturer with ID 99 was not found."));

        verify(lecturerService).deleteLecturerById(99L);
    }

    private Lecturer createLecturer(Long lecturerId) {
        return new Lecturer(
                lecturerId, "Anushka", "Wijesinghe", "anushka.wijesinghe@example.com", "Computing");
    }
}
