package com.kavithpalansuriya.course_enrolment_system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.kavithpalansuriya.course_enrolment_system.exception.BadRequestException;
import com.kavithpalansuriya.course_enrolment_system.exception.ConflictException;
import com.kavithpalansuriya.course_enrolment_system.exception.NotFoundException;
import com.kavithpalansuriya.course_enrolment_system.model.Enrolment;
import com.kavithpalansuriya.course_enrolment_system.model.EnrolmentHistory;
import com.kavithpalansuriya.course_enrolment_system.model.Module;
import com.kavithpalansuriya.course_enrolment_system.model.Student;
import com.kavithpalansuriya.course_enrolment_system.repository.EnrolmentRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.EnrolmentHistoryRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.ModuleRepository;
import com.kavithpalansuriya.course_enrolment_system.repository.StudentRepository;
import com.kavithpalansuriya.course_enrolment_system.service.rule.FullModuleEnrolmentRule;

// Holds enrolment rules and coordinates the repositories used by the application
@Service
public class EnrolmentService {
    private final EnrolmentRepository enrolmentRepository;
    private final EnrolmentHistoryRepository enrolmentHistoryRepository;
    private final StudentRepository studentRepository;
    private final ModuleRepository moduleRepository;
    private final FullModuleEnrolmentRule fullModuleEnrolmentRule;

    // Constructor injection supplies storage and the configured full-module strategy
    public EnrolmentService(
            EnrolmentRepository enrolmentRepository,
            EnrolmentHistoryRepository enrolmentHistoryRepository,
            StudentRepository studentRepository,
            ModuleRepository moduleRepository,
            FullModuleEnrolmentRule fullModuleEnrolmentRule) {
        this.enrolmentRepository = enrolmentRepository;
        this.enrolmentHistoryRepository = enrolmentHistoryRepository;
        this.studentRepository = studentRepository;
        this.moduleRepository = moduleRepository;
        this.fullModuleEnrolmentRule = fullModuleEnrolmentRule;
    }

    // Basic operations delegate directly to the repository
    public Enrolment saveEnrolment(Enrolment enrolment) {
        return enrolmentRepository.saveEnrolment(enrolment);
    }

    public List<Enrolment> getAllEnrolments() {
        return enrolmentRepository.getAllEnrolments();
    }

    // Check that the student exists then use Java Streams to find their current enrolments
    public List<Enrolment> getEnrolmentsByStudentId(Long studentId) {
        if (studentId == null) {
            throw new BadRequestException("Student ID must not be null.");
        }
        if (studentRepository.findStudentById(studentId).isEmpty()) {
            throw new NotFoundException("Student with ID " + studentId + " was not found.");
        }

        return enrolmentRepository.getAllEnrolments().stream()
                .filter(Objects::nonNull)
                .filter(enrolment -> enrolment.getStudent() != null
                        && Objects.equals(enrolment.getStudent().getStudentId(), studentId))
                .toList();
    }

    // Check that the student exists before returning their history
    public List<EnrolmentHistory> getEnrolmentHistoryByStudentId(Long studentId) {
        if (studentId == null) {
            throw new BadRequestException("Student ID must not be null.");
        }
        if (studentRepository.findStudentById(studentId).isEmpty()) {
            throw new NotFoundException("Student with ID " + studentId + " was not found.");
        }

        return enrolmentHistoryRepository.getHistoryByStudentId(studentId);
    }

    // Optional shows when an enrolment may not be found
    public Optional<Enrolment> findEnrolmentById(Long enrolmentId) {
        return enrolmentRepository.findEnrolmentById(enrolmentId);
    }

    // Record the deletion event before removing the enrolment from active storage
    public void deleteEnrolmentById(Long enrolmentId) {
        Enrolment existingEnrolment = enrolmentRepository.findEnrolmentById(enrolmentId)
                .orElseThrow(() -> new NotFoundException(
                        "Enrolment with ID " + enrolmentId + " was not found."));
        recordHistory(existingEnrolment, EnrolmentHistory.EventType.DELETED);
        enrolmentRepository.deleteEnrolmentById(enrolmentId);
    }

    public boolean enrolmentExistsById(Long enrolmentId) {
        return enrolmentRepository.enrolmentExistsById(enrolmentId);
    }

    // Validate both IDs and load their records before applying the enrolment rules
    public Enrolment enrolStudent(Long studentId, Long moduleId) {
        if (studentId == null) {
            throw new BadRequestException("Student ID must not be null.");
        }
        if (moduleId == null) {
            throw new BadRequestException("Module ID must not be null.");
        }

        Student student = studentRepository.findStudentById(studentId)
                .orElseThrow(() -> new NotFoundException("Student with ID " + studentId + " was not found."));
        Module module = moduleRepository.findModuleById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module with ID " + moduleId + " was not found."));
        List<Enrolment> existingEnrolments = enrolmentRepository.getAllEnrolments();

        // Java Streams check for duplicates then count enrolled students to see if the module is full
        boolean alreadyEnrolled = existingEnrolments.stream()
                .filter(Objects::nonNull)
                .anyMatch(existing -> existing.getStudent() != null
                        && existing.getModule() != null
                        && Objects.equals(existing.getStudent().getStudentId(), studentId)
                        && Objects.equals(existing.getModule().getModuleId(), moduleId));
        if (alreadyEnrolled) {
            throw new ConflictException(
                    "Student with ID " + studentId + " is already enrolled in module with ID " + moduleId + ".");
        }

        long enrolledCount = existingEnrolments.stream()
                .filter(Objects::nonNull)
                .filter(existing -> existing.getModule() != null
                        && Objects.equals(existing.getModule().getModuleId(), moduleId))
                .filter(existing -> existing.getStatus() == Enrolment.Status.ENROLLED)
                .count();

        Enrolment.Status status = enrolledCount < module.getCapacity()
                ? Enrolment.Status.ENROLLED
                : fullModuleEnrolmentRule.getStatusWhenFull();

        // Java Streams find the highest active and history IDs so deleted IDs are not reused
        long highestActiveId = existingEnrolments.stream()
                .filter(Objects::nonNull)
                .map(Enrolment::getEnrolmentId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        long highestHistoricalId = enrolmentHistoryRepository.getAllHistory().stream()
                .filter(Objects::nonNull)
                .map(EnrolmentHistory::getEnrolmentId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        long highestExistingId = Math.max(highestActiveId, highestHistoricalId);
        if (highestExistingId == Long.MAX_VALUE) {
            throw new IllegalStateException("Cannot generate another enrolment ID.");
        }

        Enrolment enrolment = new Enrolment(
                highestExistingId + 1, student, module, LocalDate.now(), status);
        Enrolment savedEnrolment = enrolmentRepository.saveEnrolment(enrolment);
        recordHistory(savedEnrolment, EnrolmentHistory.EventType.CREATED);
        return savedEnrolment;
    }

    // Save a copy of the enrolment details with the event
    private void recordHistory(Enrolment enrolment, EnrolmentHistory.EventType eventType) {
        // Java Streams find the highest history ID before the next record is saved
        long highestHistoryId = enrolmentHistoryRepository.getAllHistory().stream()
                .filter(Objects::nonNull)
                .map(EnrolmentHistory::getHistoryId)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        if (highestHistoryId == Long.MAX_VALUE) {
            throw new IllegalStateException("Cannot generate another enrolment history ID.");
        }

        Student student = enrolment.getStudent();
        Module module = enrolment.getModule();
        EnrolmentHistory history = new EnrolmentHistory(
                highestHistoryId + 1,
                enrolment.getEnrolmentId(),
                student == null ? null : student.getStudentId(),
                module == null ? null : module.getModuleId(),
                module == null ? null : module.getModuleCode(),
                module == null ? null : module.getModuleName(),
                eventType,
                enrolment.getStatus(),
                LocalDateTime.now());
        enrolmentHistoryRepository.saveHistory(history);
    }
}
