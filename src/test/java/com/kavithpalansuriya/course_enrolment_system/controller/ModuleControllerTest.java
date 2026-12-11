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
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.service.ModuleService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(ModuleController.class)
class ModuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ModuleService moduleService;

    @Test
    void createsModuleAndReturns201() throws Exception {
        Module module = createModule(1L);
        when(moduleService.createModule(any(Module.class))).thenReturn(module);

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(module)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.moduleId").value(1))
                .andExpect(jsonPath("$.moduleCode").value("5COSC019C"))
                .andExpect(jsonPath("$.moduleName").value("Object Oriented Programming"))
                .andExpect(jsonPath("$.capacity").value(100))
                .andExpect(jsonPath("$.credits").value(20));

        verify(moduleService).createModule(any(Module.class));
    }

    @Test
    void returns409WhenCreatingModuleWithExistingId() throws Exception {
        Module module = createModule(1L);
        when(moduleService.createModule(any(Module.class)))
                .thenThrow(new ConflictException("A module with ID 1 already exists."));

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(module)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("A module with ID 1 already exists."));

        verify(moduleService).createModule(any(Module.class));
    }

    @Test
    void returns400WhenCreatingModuleWithoutId() throws Exception {
        String moduleWithoutId = """
                {"moduleCode":"5COSC019C","moduleName":"Object Oriented Programming","capacity":100,"credits":20}
                """;

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moduleWithoutId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("moduleId")));

        verify(moduleService, never()).createModule(any(Module.class));
    }

    @Test
    void returns400WhenCreatingModuleWithNullId() throws Exception {
        Module module = createModule(null);

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(module)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("moduleId")));

        verify(moduleService, never()).createModule(any(Module.class));
    }

    @Test
    void returns400WhenCreatingModuleWithBlankCode() throws Exception {
        String invalidModule = """
                {"moduleId":3,"moduleCode":" ","moduleName":"Object Oriented Programming","capacity":100,"credits":20}
                """;

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidModule))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("moduleCode")));

        verify(moduleService, never()).createModule(any(Module.class));
    }

    @Test
    void returns400WhenCreatingModuleWithBlankName() throws Exception {
        String invalidModule = """
                {"moduleId":4,"moduleCode":"5COSC019C","moduleName":"","capacity":100,"credits":20}
                """;

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidModule))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("moduleName")));

        verify(moduleService, never()).createModule(any(Module.class));
    }

    @Test
    void returns400WhenCreatingModuleWithNegativeCapacity() throws Exception {
        String invalidModule = """
                {"moduleId":5,"moduleCode":"5COSC019C","moduleName":"Object Oriented Programming","capacity":-1,"credits":20}
                """;

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidModule))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("capacity")));

        verify(moduleService, never()).createModule(any(Module.class));
    }

    @Test
    void returns400WhenCreatingModuleWithNegativeCredits() throws Exception {
        String invalidModule = """
                {"moduleId":6,"moduleCode":"5COSC019C","moduleName":"Object Oriented Programming","capacity":100,"credits":-1}
                """;

        mockMvc.perform(post("/modules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidModule))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("credits")));

        verify(moduleService, never()).createModule(any(Module.class));
    }

    @Test
    void returnsAllModulesAsJson() throws Exception {
        when(moduleService.getAllModules()).thenReturn(List.of(
                createModule(1L),
                new Module(2L, "5COSC020C", "Software Development", 80, 20)));

        mockMvc.perform(get("/modules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].moduleId").value(1))
                .andExpect(jsonPath("$[0].moduleCode").value("5COSC019C"))
                .andExpect(jsonPath("$[1].moduleId").value(2))
                .andExpect(jsonPath("$[1].moduleName").value("Software Development"));
    }

    @Test
    void searchesModulesByNameAndReturnsMatches() throws Exception {
        when(moduleService.searchModulesByName("Programming"))
                .thenReturn(List.of(createModule(1L)));

        mockMvc.perform(get("/modules/search").param("name", "Programming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].moduleId").value(1))
                .andExpect(jsonPath("$[0].moduleCode").value("5COSC019C"))
                .andExpect(jsonPath("$[0].moduleName").value("Object Oriented Programming"));

        verify(moduleService).searchModulesByName("Programming");
    }

    @Test
    void returnsEmptyArrayWhenNoModulesMatchSearch() throws Exception {
        when(moduleService.searchModulesByName("History")).thenReturn(List.of());

        mockMvc.perform(get("/modules/search").param("name", "History"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void returns400WhenModuleSearchNameIsMissing() throws Exception {
        mockMvc.perform(get("/modules/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Search name must not be blank."));
    }

    @Test
    void returns400WhenModuleSearchNameIsBlank() throws Exception {
        mockMvc.perform(get("/modules/search").param("name", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Search name must not be blank."));
    }

    @Test
    void returnsModuleSummaryWithTotalCount() throws Exception {
        when(moduleService.getTotalModuleCount()).thenReturn(5L);

        mockMvc.perform(get("/modules/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalModules").value(5));

        verify(moduleService).getTotalModuleCount();
    }

    @Test
    void returnsModuleSummaryWhenThereAreNoModules() throws Exception {
        when(moduleService.getTotalModuleCount()).thenReturn(0L);

        mockMvc.perform(get("/modules/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalModules").value(0));
    }

    @Test
    void returnsModuleByIdAsJson() throws Exception {
        when(moduleService.findModuleById(1L)).thenReturn(Optional.of(createModule(1L)));

        mockMvc.perform(get("/modules/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moduleId").value(1))
                .andExpect(jsonPath("$.moduleCode").value("5COSC019C"))
                .andExpect(jsonPath("$.moduleName").value("Object Oriented Programming"))
                .andExpect(jsonPath("$.capacity").value(100))
                .andExpect(jsonPath("$.credits").value(20));
    }

    @Test
    void returns404WhenModuleIdIsMissing() throws Exception {
        when(moduleService.findModuleById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/modules/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Module with ID 99 was not found."));
    }

    @Test
    void returns400JsonWhenModulePathIdIsNotNumeric() throws Exception {
        mockMvc.perform(get("/modules/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("A path parameter has an invalid format."));
    }

    @Test
    void updatesExistingModuleAndReturns200() throws Exception {
        Module updatedModule = new Module(1L, "5COSC019C", "Object Oriented Programming", 120, 20);
        when(moduleService.updateModule(eq(1L), any(Module.class))).thenReturn(updatedModule);

        mockMvc.perform(put("/modules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedModule)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.moduleId").value(1))
                .andExpect(jsonPath("$.capacity").value(120));

        verify(moduleService).updateModule(eq(1L), any(Module.class));
    }

    @Test
    void returns404WhenUpdatingMissingModuleEvenWhenBodyIdDiffers() throws Exception {
        when(moduleService.updateModule(eq(99L), any(Module.class)))
                .thenThrow(new NotFoundException("Module with ID 99 was not found."));

        mockMvc.perform(put("/modules/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createModule(1L))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Module with ID 99 was not found."));

        verify(moduleService).updateModule(eq(99L), any(Module.class));
    }

    @Test
    void returns400AndDoesNotSaveWhenUpdateBodyIdDoesNotMatchUrlId() throws Exception {
        when(moduleService.updateModule(eq(1L), any(Module.class)))
                .thenThrow(new BadRequestException("The module ID in the body must match the URL ID."));

        mockMvc.perform(put("/modules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createModule(2L))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("The module ID in the body must match the URL ID."));

        verify(moduleService).updateModule(eq(1L), any(Module.class));
    }

    @Test
    void deletesExistingModuleAndReturns204() throws Exception {
        mockMvc.perform(delete("/modules/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(moduleService).deleteModuleById(1L);
    }

    @Test
    void returns404WhenDeletingMissingModule() throws Exception {
        doThrow(new NotFoundException("Module with ID 99 was not found."))
                .when(moduleService).deleteModuleById(99L);

        mockMvc.perform(delete("/modules/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Module with ID 99 was not found."));

        verify(moduleService).deleteModuleById(99L);
    }

    private Module createModule(Long moduleId) {
        return new Module(moduleId, "5COSC019C", "Object Oriented Programming", 100, 20);
    }
}
