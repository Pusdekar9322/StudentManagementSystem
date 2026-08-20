package com.sms.service;

import com.sms.model.*;
import com.sms.repository.CourseRepository;
import com.sms.repository.FileStorageService;
import com.sms.repository.StudentRepository;
import com.sms.util.ValidationUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for managing courses, enrollments, and grading.
 */
public class CourseService {
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final FileStorageService storageService;

    public CourseService(CourseRepository courseRepository, StudentRepository studentRepository, FileStorageService storageService) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.storageService = storageService;
    }

    public Course addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course details cannot be empty.");
        }

        if (!ValidationUtils.isValidCourseCode(course.getCourseCode())) {
            throw new IllegalArgumentException("Invalid course code. E.g. CS101, MATH201.");
        }

        if (courseRepository.existsByCode(course.getCourseCode())) {
            throw new IllegalArgumentException("Course with code '" + course.getCourseCode() + "' already exists.");
        }

        if (!ValidationUtils.isNonEmpty(course.getCourseName())) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }

        if (!ValidationUtils.isValidCreditHours(course.getCreditHours())) {
            throw new IllegalArgumentException("Credit hours must be between 1 and 12.");
        }

        if (!ValidationUtils.isValidCapacity(course.getMaxCapacity())) {
            throw new IllegalArgumentException("Max capacity must be between 1 and 1000.");
        }

        Course saved = courseRepository.save(course);
        persist();
        return saved;
    }

    public Course updateCourse(Course updated) {
        if (updated == null || updated.getCourseCode() == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        Course existing = courseRepository.findByCode(updated.getCourseCode())
                .orElseThrow(() -> new IllegalArgumentException("Course '" + updated.getCourseCode() + "' not found."));

        if (!ValidationUtils.isNonEmpty(updated.getCourseName())) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }

        if (!ValidationUtils.isValidCreditHours(updated.getCreditHours())) {
            throw new IllegalArgumentException("Credit hours must be between 1 and 12.");
        }

        if (!ValidationUtils.isValidCapacity(updated.getMaxCapacity())) {
            throw new IllegalArgumentException("Max capacity must be between 1 and 1000.");
        }

        existing.setCourseName(updated.getCourseName());
        existing.setDepartment(updated.getDepartment());
        existing.setCreditHours(updated.getCreditHours());
        existing.setInstructor(updated.getInstructor());
        existing.setMaxCapacity(updated.getMaxCapacity());

        courseRepository.save(existing);
        persist();
        return existing;
    }

    public boolean deleteCourse(String courseCode) {
        boolean deleted = courseRepository.deleteByCode(courseCode);
        if (deleted) {
            // Also clean up any enrollments for this course
            for (Student s : studentRepository.findAll()) {
                s.removeEnrollment(courseCode, null);
            }
            persist();
        }
        return deleted;
    }

    public Optional<Course> getCourseByCode(String courseCode) {
        return courseRepository.findByCode(courseCode);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Map<String, Course> getCourseMap() {
        return courseRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCourseCode().toUpperCase(), c -> c));
    }

    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchByNameOrCode(keyword);
    }

    public int getEnrollmentCount(String courseCode) {
        int count = 0;
        for (Student s : studentRepository.findAll()) {
            for (Enrollment e : s.getEnrollments()) {
                if (e.getCourseCode().equalsIgnoreCase(courseCode)) {
                    count++;
                }
            }
        }
        return count;
    }

    public Enrollment enrollStudentInCourse(String studentId, String courseCode, String semester, int academicYear) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student with ID '" + studentId + "' not found."));

        if (student.getStatus() == StudentStatus.SUSPENDED || student.getStatus() == StudentStatus.GRADUATED) {
            throw new IllegalStateException("Student status is '" + student.getStatus().getDisplayName() + "'. Enrollment not permitted.");
        }

        Course course = courseRepository.findByCode(courseCode)
                .orElseThrow(() -> new IllegalArgumentException("Course with code '" + courseCode + "' not found."));

        // Check for duplicate enrollment in same semester
        boolean alreadyEnrolled = student.getEnrollments().stream()
                .anyMatch(e -> e.getCourseCode().equalsIgnoreCase(courseCode) && e.getSemester().equalsIgnoreCase(semester));
        if (alreadyEnrolled) {
            throw new IllegalArgumentException("Student " + studentId + " is already enrolled in " + courseCode + " for " + semester + ".");
        }

        // Check course capacity
        int currentEnrolled = getEnrollmentCount(courseCode);
        if (currentEnrolled >= course.getMaxCapacity()) {
            throw new IllegalStateException("Course " + courseCode + " has reached its maximum capacity (" + course.getMaxCapacity() + ").");
        }

        Enrollment enrollment = new Enrollment(studentId, courseCode, semester, academicYear);
        student.addEnrollment(enrollment);
        studentRepository.save(student);
        persist();
        return enrollment;
    }

    public boolean dropStudentFromCourse(String studentId, String courseCode, String semester) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student with ID '" + studentId + "' not found."));

        boolean removed = student.removeEnrollment(courseCode, semester);
        if (removed) {
            studentRepository.save(student);
            persist();
        }
        return removed;
    }

    public boolean assignGrade(String studentId, String courseCode, String semester, Grade grade) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student with ID '" + studentId + "' not found."));

        Optional<Enrollment> optEnrollment = student.getEnrollments().stream()
                .filter(e -> e.getCourseCode().equalsIgnoreCase(courseCode) &&
                             (semester == null || e.getSemester().equalsIgnoreCase(semester)))
                .findFirst();

        if (optEnrollment.isEmpty()) {
            throw new IllegalArgumentException("Enrollment not found for student " + studentId + " in course " + courseCode + ".");
        }

        optEnrollment.get().setGrade(grade);
        studentRepository.save(student);
        persist();
        return true;
    }

    public List<Student> getEnrolledStudents(String courseCode) {
        return studentRepository.findAll().stream()
                .filter(s -> s.getEnrollments().stream().anyMatch(e -> e.getCourseCode().equalsIgnoreCase(courseCode)))
                .collect(Collectors.toList());
    }

    private void persist() {
        if (storageService != null) {
            storageService.saveData(studentRepository, courseRepository);
        }
    }
}
