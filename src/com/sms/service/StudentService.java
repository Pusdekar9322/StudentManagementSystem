package com.sms.service;

import com.sms.model.Course;
import com.sms.model.Department;
import com.sms.model.Student;
import com.sms.model.StudentStatus;
import com.sms.repository.FileStorageService;
import com.sms.repository.StudentRepository;
import com.sms.util.ValidationUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for handling Student business logic, validations, and operations.
 */
public class StudentService {
    private final StudentRepository studentRepository;
    private final FileStorageService storageService;

    public StudentService(StudentRepository studentRepository, FileStorageService storageService) {
        this.studentRepository = studentRepository;
        this.storageService = storageService;
    }

    public Student registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student information cannot be empty.");
        }

        if (!ValidationUtils.isValidId(student.getId())) {
            throw new IllegalArgumentException("Invalid Student ID format. Must be 2-20 alphanumeric characters.");
        }

        if (studentRepository.existsById(student.getId())) {
            throw new IllegalArgumentException("Student with ID '" + student.getId() + "' already exists.");
        }

        if (!ValidationUtils.isNonEmpty(student.getFirstName()) || !ValidationUtils.isNonEmpty(student.getLastName())) {
            throw new IllegalArgumentException("First and last names cannot be empty.");
        }

        if (!ValidationUtils.isValidEmail(student.getEmail())) {
            throw new IllegalArgumentException("Invalid email address format.");
        }

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("A student with email '" + student.getEmail() + "' is already registered.");
        }

        if (!ValidationUtils.isValidPhone(student.getPhone())) {
            throw new IllegalArgumentException("Invalid phone number format.");
        }

        if (!ValidationUtils.isValidYear(student.getEnrollmentYear())) {
            throw new IllegalArgumentException("Invalid enrollment year.");
        }

        Student saved = studentRepository.save(student);
        persistChanges();
        return saved;
    }

    public Student updateStudent(Student updated) {
        if (updated == null || updated.getId() == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        Student existing = studentRepository.findById(updated.getId())
                .orElseThrow(() -> new IllegalArgumentException("Student with ID '" + updated.getId() + "' not found."));

        if (!ValidationUtils.isNonEmpty(updated.getFirstName()) || !ValidationUtils.isNonEmpty(updated.getLastName())) {
            throw new IllegalArgumentException("First and last names cannot be empty.");
        }

        if (!ValidationUtils.isValidEmail(updated.getEmail())) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        // Email uniqueness check (ignore if it's the student's own email)
        Optional<Student> emailOwner = studentRepository.findByEmail(updated.getEmail());
        if (emailOwner.isPresent() && !emailOwner.get().getId().equalsIgnoreCase(updated.getId())) {
            throw new IllegalArgumentException("Email '" + updated.getEmail() + "' is already taken by another student.");
        }

        if (!ValidationUtils.isValidPhone(updated.getPhone())) {
            throw new IllegalArgumentException("Invalid phone number format.");
        }

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setDateOfBirth(updated.getDateOfBirth());
        existing.setMajor(updated.getMajor());
        existing.setDepartment(updated.getDepartment());
        existing.setEnrollmentYear(updated.getEnrollmentYear());
        existing.setStatus(updated.getStatus());

        studentRepository.save(existing);
        persistChanges();
        return existing;
    }

    public boolean deleteStudent(String id) {
        boolean deleted = studentRepository.deleteById(id);
        if (deleted) {
            persistChanges();
        }
        return deleted;
    }

    public Optional<Student> getStudentById(String id) {
        return studentRepository.findById(id);
    }

    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> searchStudents(String keyword) {
        return studentRepository.searchByName(keyword);
    }

    public List<Student> filterByDepartment(Department department) {
        return studentRepository.findByDepartment(department);
    }

    public List<Student> filterByStatus(StudentStatus status) {
        return studentRepository.findByStatus(status);
    }

    public List<Student> filterByGpaRange(double minGpa, double maxGpa, Map<String, Course> courseMap) {
        return studentRepository.findAll().stream()
                .filter(s -> {
                    double gpa = s.calculateGPA(courseMap);
                    return gpa >= minGpa && gpa <= maxGpa;
                })
                .collect(Collectors.toList());
    }

    public List<Student> sortStudents(List<Student> list, String criteria, Map<String, Course> courseMap) {
        List<Student> copy = new ArrayList<>(list);
        switch (criteria.toUpperCase()) {
            case "NAME_ASC" -> copy.sort(Comparator.comparing(Student::getFullName, String.CASE_INSENSITIVE_ORDER));
            case "NAME_DESC" -> copy.sort(Comparator.comparing(Student::getFullName, String.CASE_INSENSITIVE_ORDER).reversed());
            case "ID_ASC" -> copy.sort(Comparator.comparing(Student::getId));
            case "ID_DESC" -> copy.sort(Comparator.comparing(Student::getId).reversed());
            case "GPA_DESC" -> copy.sort((s1, s2) -> Double.compare(s2.calculateGPA(courseMap), s1.calculateGPA(courseMap)));
            case "GPA_ASC" -> copy.sort((s1, s2) -> Double.compare(s1.calculateGPA(courseMap), s2.calculateGPA(courseMap)));
            case "YEAR_DESC" -> copy.sort((s1, s2) -> Integer.compare(s2.getEnrollmentYear(), s1.getEnrollmentYear()));
            case "YEAR_ASC" -> copy.sort(Comparator.comparingInt(Student::getEnrollmentYear));
            default -> copy.sort(Comparator.comparing(Student::getId));
        }
        return copy;
    }

    private void persistChanges() {
        if (storageService != null) {
            // Note: Course repo will be saved concurrently if passed from facade or caller
        }
    }
}
