package com.kavithpalansuriya.course_enrolment_system.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.kavithpalansuriya.course_enrolment_system.service.AssessmentService;

@WebMvcTest(AssessmentController.class)
@Import(AssessmentService.class)
class AssessmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void calculatesExamWeightedMarkThroughProductionWorkflow() throws Exception {
        mockMvc.perform(post("/assessments/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assessmentType":"EXAM","maximumMarks":100,"weightPercentage":40,"achievedMark":75}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessmentType").value("Exam"))
                .andExpect(jsonPath("$.weightedMark").value(30.0));
    }

    @Test
    void calculatesCourseworkWeightedMarkThroughProductionWorkflow() throws Exception {
        mockMvc.perform(post("/assessments/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assessmentType":"COURSEWORK","maximumMarks":40,"weightPercentage":25,"achievedMark":36}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessmentType").value("Coursework"))
                .andExpect(jsonPath("$.weightedMark").value(22.5));
    }

    @Test
    void calculatesPresentationWeightedMarkThroughProductionWorkflow() throws Exception {
        mockMvc.perform(post("/assessments/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assessmentType":"PRESENTATION","maximumMarks":20,"weightPercentage":15,"achievedMark":18}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assessmentType").value("Presentation"))
                .andExpect(jsonPath("$.weightedMark").value(13.5));
    }

    @Test
    void returnsBadRequestWhenAchievedMarkExceedsMaximum() throws Exception {
        mockMvc.perform(post("/assessments/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assessmentType":"EXAM","maximumMarks":100,"weightPercentage":40,"achievedMark":101}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Achieved mark must be between zero and maximum marks."));
    }
}
