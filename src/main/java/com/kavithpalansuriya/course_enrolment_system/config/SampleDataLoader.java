package com.kavithpalansuriya.course_enrolment_system.config;

import java.util.List;
import java.util.Objects;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.Lecturer;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.service.EnrolmentService;
import com.kavithpalansuriya.course_enrolment_system.service.LecturerService;
import com.kavithpalansuriya.course_enrolment_system.service.ModuleService;
import com.kavithpalansuriya.course_enrolment_system.service.StudentService;

// Spring runs this component after startup to ensure the in-memory system has sample records
@Component
public class SampleDataLoader implements ApplicationRunner {
    // Keep at least this many records in each sample-data category
    private static final int MINIMUM_SAMPLE_COUNT = 5;

    private final StudentService studentService;
    private final ModuleService moduleService;
    private final LecturerService lecturerService;
    private final EnrolmentService enrolmentService;

    // Spring injects the services used to check and add sample data
    public SampleDataLoader(
            StudentService studentService,
            ModuleService moduleService,
            LecturerService lecturerService,
            EnrolmentService enrolmentService) {
        this.studentService = studentService;
        this.moduleService = moduleService;
        this.lecturerService = lecturerService;
        this.enrolmentService = enrolmentService;
    }

    // Add students and modules before enrolments so the records can be linked
    @Override
    public void run(ApplicationArguments args) {
        loadStudents();
        loadModules();
        loadLecturers();
        loadEnrolments();
    }

    // Add students until there are enough. Skip IDs already in use
    private void loadStudents() {
        List<Student> samples = List.of(
                new Student(null, "Kasun", "Perera", "kasunperera@gmail.com"),
                new Student(null, "Nethmi", "Fernando", "nethmifernando@gmail.com"),
                new Student(null, "Tharindu", "Silva", "tharindusilva@gmail.com"),
                new Student(null, "Kavindi", "Jayasinghe", "kavindijayasinghe@gmail.com"),
                new Student(null, "Dinuka", "Bandara", "dinukabandara@gmail.com"));
        long nextId = 1L;
        int sampleIndex = 0;

        while (studentService.getAllStudents().size() < MINIMUM_SAMPLE_COUNT) {
            while (studentService.studentExistsById(nextId)) {
                nextId++;
            }

            Student sample = samples.get(sampleIndex++ % samples.size());
            studentService.saveStudent(new Student(
                    nextId++, sample.getFirstName(), sample.getLastName(), sample.getEmail()));
        }
    }

    // Add modules until there are enough. Skip IDs already in use
    private void loadModules() {
        List<Module> samples = List.of(
                new Module(null, "5COSC019C", "Object Oriented Programming", 100, 20),
                new Module(null, "5COSC020C", "Software Development", 100, 20),
                new Module(null, "5COSC021C", "Database Systems", 100, 20),
                new Module(null, "5COSC022C", "Computer Networks", 100, 20),
                new Module(null, "5COSC023C", "Web Development", 100, 20));
        long nextId = 1L;
        int sampleIndex = 0;

        while (moduleService.getAllModules().size() < MINIMUM_SAMPLE_COUNT) {
            while (moduleService.moduleExistsById(nextId)) {
                nextId++;
            }

            Module sample = samples.get(sampleIndex++ % samples.size());
            moduleService.saveModule(new Module(
                    nextId++, sample.getModuleCode(), sample.getModuleName(),
                    sample.getCapacity(), sample.getCredits()));
        }
    }

    // Add lecturers until there are enough. Skip IDs already in use
    private void loadLecturers() {
        List<Lecturer> samples = List.of(
                new Lecturer(null, "Anushka", "Wijesinghe", "anushkawijesinghe@gmail.com", "Computing"),
                new Lecturer(null, "Malith", "Gunawardena", "malithgunawardena@gmail.com", "Computing"),
                new Lecturer(null, "Ishara", "Dissanayake", "isharadissanayake@gmail.com", "Engineering"),
                new Lecturer(null, "Sahan", "Wickramasinghe", "sahanwickramasinghe@gmail.com", "Computing"),
                new Lecturer(null, "Piumi", "Rathnayake", "piumirathnayake@gmail.com", "Engineering"));
        long nextId = 1L;
        int sampleIndex = 0;

        while (lecturerService.getAllLecturers().size() < MINIMUM_SAMPLE_COUNT) {
            while (lecturerService.lecturerExistsById(nextId)) {
                nextId++;
            }

            Lecturer sample = samples.get(sampleIndex++ % samples.size());
            lecturerService.saveLecturer(new Lecturer(
                    nextId++, sample.getFirstName(), sample.getLastName(),
                    sample.getEmail(), sample.getDepartment()));
        }
    }

    // Java Streams check each student and module pair for an existing enrolment
    private void loadEnrolments() {
        List<Student> students = studentService.getAllStudents();
        List<Module> modules = moduleService.getAllModules();
        List<Enrolment> enrolments = enrolmentService.getAllEnrolments();

        for (Student student : students) {
            for (Module module : modules) {
                if (enrolments.size() >= MINIMUM_SAMPLE_COUNT) {
                    return;
                }

                boolean alreadyExists = enrolments.stream()
                        .filter(Objects::nonNull)
                        .anyMatch(enrolment -> enrolment.getStudent() != null
                                && enrolment.getModule() != null
                                && Objects.equals(enrolment.getStudent().getStudentId(), student.getStudentId())
                                && Objects.equals(enrolment.getModule().getModuleId(), module.getModuleId()));
                if (!alreadyExists) {
                    enrolments.add(enrolmentService.enrolStudent(
                            student.getStudentId(), module.getModuleId()));
                }
            }
        }
    }
}
