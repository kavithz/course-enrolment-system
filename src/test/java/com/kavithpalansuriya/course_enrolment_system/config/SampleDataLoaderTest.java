package com.kavithpalansuriya.course_enrolment_system.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;
import com.kavithpalansuriya.course_enrolment_system.service.LecturerService;
import com.kavithpalansuriya.course_enrolment_system.service.ModuleService;
import com.kavithpalansuriya.course_enrolment_system.service.StudentService;

@SpringBootTest
class SampleDataLoaderTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private LecturerService lecturerService;

    @Autowired
    private EnrolmentService enrolmentService;

    @Autowired
    private SampleDataLoader sampleDataLoader;

    @Test
    void loadsAtLeastFiveStudentsAtStartup() {
        assertTrue(studentService.getAllStudents().size() >= 5);
    }

    @Test
    void loadsAtLeastFiveModulesAtStartup() {
        assertTrue(moduleService.getAllModules().size() >= 5);
    }

    @Test
    void loadsAtLeastFiveLecturersAtStartup() {
        assertTrue(lecturerService.getAllLecturers().size() >= 5);
    }

    @Test
    void loadsAtLeastFiveEnrolmentsAtStartup() {
        assertTrue(enrolmentService.getAllEnrolments().size() >= 5);
    }

    @Test
    void enrolmentsReferenceExistingStudentsAndModulesAndHaveUniqueIds() {
        Set<Long> enrolmentIds = new HashSet<>();

        for (Enrolment enrolment : enrolmentService.getAllEnrolments()) {
            assertTrue(studentService.findStudentById(enrolment.getStudent().getStudentId()).isPresent());
            assertTrue(moduleService.findModuleById(enrolment.getModule().getModuleId()).isPresent());
            assertTrue(enrolmentIds.add(enrolment.getEnrolmentId()));
        }
    }

    @Test
    void runningTheLoaderAgainDoesNotAddDuplicateSamples() throws Exception {
        int studentCount = studentService.getAllStudents().size();
        int moduleCount = moduleService.getAllModules().size();
        int lecturerCount = lecturerService.getAllLecturers().size();
        int enrolmentCount = enrolmentService.getAllEnrolments().size();
        ApplicationArguments arguments = new DefaultApplicationArguments(new String[0]);

        sampleDataLoader.run(arguments);

        assertEquals(studentCount, studentService.getAllStudents().size());
        assertEquals(moduleCount, moduleService.getAllModules().size());
        assertEquals(lecturerCount, lecturerService.getAllLecturers().size());
        assertEquals(enrolmentCount, enrolmentService.getAllEnrolments().size());
    }
}
