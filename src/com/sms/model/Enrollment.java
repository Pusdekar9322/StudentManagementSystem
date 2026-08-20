package com.sms.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents the enrollment of a student in a specific course.
 */
public class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String enrollmentId;
    private String studentId;
    private String courseCode;
    private String semester;
    private int academicYear;
    private Grade grade;
    private LocalDate enrollmentDate;

    public Enrollment(String studentId, String courseCode, String semester, int academicYear) {
        this(studentId + "-" + courseCode + "-" + semester.replaceAll("\\s+", ""), studentId, courseCode, semester, academicYear, Grade.IN_PROGRESS, LocalDate.now());
    }

    public Enrollment(String enrollmentId, String studentId, String courseCode, String semester, int academicYear, Grade grade, LocalDate enrollmentDate) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.courseCode = courseCode != null ? courseCode.trim().toUpperCase() : "";
        this.semester = semester;
        this.academicYear = academicYear;
        this.grade = grade != null ? grade : Grade.IN_PROGRESS;
        this.enrollmentDate = enrollmentDate != null ? enrollmentDate : LocalDate.now();
    }

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(String enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode != null ? courseCode.trim().toUpperCase() : "";
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade != null ? grade : Grade.IN_PROGRESS;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment that)) return false;
        return Objects.equals(studentId, that.studentId) &&
               Objects.equals(courseCode, that.courseCode) &&
               Objects.equals(semester, that.semester);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseCode, semester);
    }

    @Override
    public String toString() {
        return "Enrollment: " + studentId + " in " + courseCode + " (" + semester + " " + academicYear + ") - Grade: " + grade.getLetter();
    }
}
