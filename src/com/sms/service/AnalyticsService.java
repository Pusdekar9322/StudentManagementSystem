package com.sms.service;

import com.sms.model.*;
import com.sms.repository.CourseRepository;
import com.sms.repository.StudentRepository;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for institutional analytics, Dean's List, statistics,
 * transcript generation, and report exporting.
 */
public class AnalyticsService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public AnalyticsService(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<Student> allStudents = studentRepository.findAll();
        List<Course> allCourses = courseRepository.findAll();
        Map<String, Course> courseMap = courseRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCourseCode().toUpperCase(), c -> c));

        long activeCount = allStudents.stream().filter(s -> s.getStatus() == StudentStatus.ACTIVE).count();
        long graduatedCount = allStudents.stream().filter(s -> s.getStatus() == StudentStatus.GRADUATED).count();

        int totalEnrollments = allStudents.stream().mapToInt(s -> s.getEnrollments().size()).sum();

        double avgGpa = allStudents.stream()
                .filter(s -> !s.getEnrollments().isEmpty())
                .mapToDouble(s -> s.calculateGPA(courseMap))
                .average()
                .orElse(0.0);

        stats.put("totalStudents", allStudents.size());
        stats.put("activeStudents", activeCount);
        stats.put("graduatedStudents", graduatedCount);
        stats.put("totalCourses", allCourses.size());
        stats.put("totalEnrollments", totalEnrollments);
        stats.put("averageGPA", Math.round(avgGpa * 100.0) / 100.0);

        return stats;
    }

    public List<Student> getDeansList(int topN) {
        Map<String, Course> courseMap = courseRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCourseCode().toUpperCase(), c -> c));

        return studentRepository.findAll().stream()
                .filter(s -> s.getStatus() == StudentStatus.ACTIVE && !s.getEnrollments().isEmpty())
                .sorted((s1, s2) -> Double.compare(s2.calculateGPA(courseMap), s1.calculateGPA(courseMap)))
                .limit(topN)
                .collect(Collectors.toList());
    }

    public Map<Department, Double> getAverageGpaByDepartment() {
        Map<String, Course> courseMap = courseRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCourseCode().toUpperCase(), c -> c));

        Map<Department, List<Student>> byDept = studentRepository.findAll().stream()
                .collect(Collectors.groupingBy(Student::getDepartment));

        Map<Department, Double> avgMap = new LinkedHashMap<>();
        for (Department dept : Department.values()) {
            List<Student> students = byDept.getOrDefault(dept, List.of());
            if (!students.isEmpty()) {
                double avg = students.stream()
                        .filter(s -> !s.getEnrollments().isEmpty())
                        .mapToDouble(s -> s.calculateGPA(courseMap))
                        .average()
                        .orElse(0.0);
                avgMap.put(dept, Math.round(avg * 100.0) / 100.0);
            }
        }
        return avgMap;
    }

    public String generateTranscript(String studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student with ID '" + studentId + "' not found."));

        Map<String, Course> courseMap = courseRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCourseCode().toUpperCase(), c -> c));

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================================\n");
        sb.append("                               OFFICIAL ACADEMIC TRANSCRIPT                             \n");
        sb.append("========================================================================================\n");
        sb.append(String.format(" Student Name : %-30s Student ID    : %-15s\n", student.getFullName(), student.getId()));
        sb.append(String.format(" Department   : %-30s Major         : %-15s\n", student.getDepartment().getFullName(), student.getMajor()));
        sb.append(String.format(" Email        : %-30s Phone         : %-15s\n", student.getEmail(), student.getPhone()));
        sb.append(String.format(" Date of Birth: %-30s Status        : %-15s\n",
                student.getDateOfBirth().format(DateTimeFormatter.ISO_LOCAL_DATE), student.getStatus().getDisplayName()));
        sb.append("----------------------------------------------------------------------------------------\n");
        sb.append(String.format(" %-10s | %-32s | %-6s | %-12s | %-6s | %-6s\n",
                "COURSE", "COURSE TITLE", "CREDIT", "SEMESTER", "GRADE", "POINTS"));
        sb.append("----------------------------------------------------------------------------------------\n");

        if (student.getEnrollments().isEmpty()) {
            sb.append("                            No course enrollments on record.                            \n");
        } else {
            for (Enrollment e : student.getEnrollments()) {
                Course c = courseMap.get(e.getCourseCode().toUpperCase());
                String title = c != null ? c.getCourseName() : "Unknown Course";
                int credits = c != null ? c.getCreditHours() : 3;
                String gradeStr = e.getGrade().getLetter();
                String pointStr = e.getGrade().isGraded() ? String.format("%.1f", e.getGrade().getGradePoint()) : "N/A";

                if (title.length() > 32) title = title.substring(0, 29) + "...";

                sb.append(String.format(" %-10s | %-32s | %-6d | %-12s | %-6s | %-6s\n",
                        e.getCourseCode(), title, credits, e.getSemester(), gradeStr, pointStr));
            }
        }

        sb.append("----------------------------------------------------------------------------------------\n");
        double gpa = student.calculateGPA(courseMap);
        int earnedCredits = student.getTotalEarnedCredits(courseMap);
        sb.append(String.format(" Cumulative GPA (CGPA): %.2f / 4.00    |    Total Earned Credits: %d\n", gpa, earnedCredits));
        sb.append("========================================================================================\n");

        return sb.toString();
    }

    public boolean exportTranscriptToFile(String studentId, String filePath) {
        try {
            String transcript = generateTranscript(studentId);
            try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
                out.print(transcript);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Failed to export transcript: " + e.getMessage());
            return false;
        }
    }
}
