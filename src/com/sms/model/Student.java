package com.sms.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Represents a student, extending the base Person class.
 */
public class Student extends Person {
    private static final long serialVersionUID = 1L;

    private String major;
    private Department department;
    private int enrollmentYear;
    private StudentStatus status;
    private final List<Enrollment> enrollments;

    public Student(String id, String firstName, String lastName, String email, String phone,
                   LocalDate dateOfBirth, String major, Department department, int enrollmentYear, StudentStatus status) {
        super(id, firstName, lastName, email, phone, dateOfBirth);
        this.major = major != null ? major.trim() : "Undeclared";
        this.department = department != null ? department : Department.COMPUTER_SCIENCE;
        this.enrollmentYear = enrollmentYear;
        this.status = status != null ? status : StudentStatus.ACTIVE;
        this.enrollments = new ArrayList<>();
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major != null ? major.trim() : "Undeclared";
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department != null ? department : Department.COMPUTER_SCIENCE;
    }

    public int getEnrollmentYear() {
        return enrollmentYear;
    }

    public void setEnrollmentYear(int enrollmentYear) {
        this.enrollmentYear = enrollmentYear;
    }

    public StudentStatus getStatus() {
        return status;
    }

    public void setStatus(StudentStatus status) {
        this.status = status != null ? status : StudentStatus.ACTIVE;
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    public void addEnrollment(Enrollment enrollment) {
        if (enrollment != null && !enrollments.contains(enrollment)) {
            enrollments.add(enrollment);
        }
    }

    public boolean removeEnrollment(String courseCode, String semester) {
        return enrollments.removeIf(e -> e.getCourseCode().equalsIgnoreCase(courseCode) &&
                (semester == null || e.getSemester().equalsIgnoreCase(semester)));
    }

    public void clearEnrollments() {
        enrollments.clear();
    }

    /**
     * Calculates the Cumulative GPA (CGPA) on a 4.0 scale based on weighted course credits.
     */
    public double calculateGPA(Map<String, Course> courseMap) {
        double totalQualityPoints = 0.0;
        int totalGradedCredits = 0;

        for (Enrollment enrollment : enrollments) {
            Grade grade = enrollment.getGrade();
            if (grade != null && grade.isGraded()) {
                Course course = courseMap != null ? courseMap.get(enrollment.getCourseCode().toUpperCase()) : null;
                int credits = (course != null) ? course.getCreditHours() : 3; // Default 3 credits if not found
                totalQualityPoints += (grade.getGradePoint() * credits);
                totalGradedCredits += credits;
            }
        }

        if (totalGradedCredits == 0) {
            return 0.0;
        }

        double gpa = totalQualityPoints / totalGradedCredits;
        return Math.round(gpa * 100.0) / 100.0; // Round to 2 decimal places
    }

    /**
     * Calculates total earned credits (passing grades).
     */
    public int getTotalEarnedCredits(Map<String, Course> courseMap) {
        int earnedCredits = 0;
        for (Enrollment enrollment : enrollments) {
            Grade grade = enrollment.getGrade();
            if (grade != null && grade.isPassing()) {
                Course course = courseMap != null ? courseMap.get(enrollment.getCourseCode().toUpperCase()) : null;
                int credits = (course != null) ? course.getCreditHours() : 3;
                earnedCredits += credits;
            }
        }
        return earnedCredits;
    }

    @Override
    public String toString() {
        return "Student: " + getFullName() + " | ID: " + getId() + " | Dept: " + department.getFullName() +
               " | Major: " + major + " | Status: " + status.getDisplayName();
    }
}
