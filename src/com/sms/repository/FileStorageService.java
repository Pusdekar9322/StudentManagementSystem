package com.sms.repository;

import com.sms.model.*;
import com.sms.util.Constants;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

/**
 * Handles CSV persistence for Students, Courses, and Enrollments,
 * and provides sample seed data when data files do not exist.
 */
public class FileStorageService {
    private final String dataDirectory;
    private final String studentsFilePath;
    private final String coursesFilePath;
    private final String enrollmentsFilePath;

    public FileStorageService() {
        this(Constants.DATA_DIR, Constants.STUDENTS_FILE, Constants.COURSES_FILE, Constants.ENROLLMENTS_FILE);
    }

    public FileStorageService(String dataDirectory, String studentsFilePath, String coursesFilePath, String enrollmentsFilePath) {
        this.dataDirectory = dataDirectory;
        this.studentsFilePath = studentsFilePath;
        this.coursesFilePath = coursesFilePath;
        this.enrollmentsFilePath = enrollmentsFilePath;
        ensureDirectoryExists();
    }

    private void ensureDirectoryExists() {
        try {
            Path path = Paths.get(dataDirectory);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not create data directory: " + e.getMessage());
        }
    }

    /**
     * Loads courses, students, and enrollments from CSV files.
     * If no files exist, seeds default data.
     */
    public void loadData(StudentRepository studentRepo, CourseRepository courseRepo) {
        File cFile = new File(coursesFilePath);
        File sFile = new File(studentsFilePath);

        if (!cFile.exists() || !sFile.exists()) {
            seedSampleData(studentRepo, courseRepo);
            saveData(studentRepo, courseRepo);
            return;
        }

        loadCourses(courseRepo);
        loadStudents(studentRepo);
        loadEnrollments(studentRepo);
    }

    private void loadCourses(CourseRepository courseRepo) {
        File file = new File(coursesFilePath);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // Skip CSV header
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length >= 6) {
                    String code = parts[0].trim();
                    String name = parts[1].trim();
                    Department dept = Department.fromString(parts[2].trim());
                    int credits = Integer.parseInt(parts[3].trim());
                    String instructor = parts[4].trim();
                    int maxCap = Integer.parseInt(parts[5].trim());

                    Course course = new Course(code, name, dept, credits, instructor, maxCap);
                    courseRepo.save(course);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading courses: " + e.getMessage());
        }
    }

    private void loadStudents(StudentRepository studentRepo) {
        File file = new File(studentsFilePath);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // Skip CSV header
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length >= 8) {
                    String id = parts[0].trim();
                    String firstName = parts[1].trim();
                    String lastName = parts[2].trim();
                    String email = parts[3].trim();
                    String phone = parts[4].trim();
                    LocalDate dob = LocalDate.parse(parts[5].trim());
                    String major = parts[6].trim();
                    Department dept = Department.fromString(parts[7].trim());
                    int year = parts.length > 8 ? Integer.parseInt(parts[8].trim()) : 2023;
                    StudentStatus status = parts.length > 9 ? StudentStatus.fromString(parts[9].trim()) : StudentStatus.ACTIVE;

                    Student student = new Student(id, firstName, lastName, email, phone, dob, major, dept, year, status);
                    studentRepo.save(student);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading students: " + e.getMessage());
        }
    }

    private void loadEnrollments(StudentRepository studentRepo) {
        File file = new File(enrollmentsFilePath);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // Skip CSV header
                    continue;
                }
                if (line.trim().isEmpty()) continue;

                String[] parts = parseCsvLine(line);
                if (parts.length >= 6) {
                    String studentId = parts[0].trim();
                    String courseCode = parts[1].trim();
                    String semester = parts[2].trim();
                    int year = Integer.parseInt(parts[3].trim());
                    Grade grade = Grade.fromLetter(parts[4].trim());
                    LocalDate date = LocalDate.parse(parts[5].trim());

                    Optional<Student> optStudent = studentRepo.findById(studentId);
                    if (optStudent.isPresent()) {
                        Enrollment enrollment = new Enrollment(studentId + "-" + courseCode + "-" + semester.replaceAll("\\s+", ""),
                                studentId, courseCode, semester, year, grade, date);
                        optStudent.get().addEnrollment(enrollment);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading enrollments: " + e.getMessage());
        }
    }

    /**
     * Saves all data to CSV files.
     */
    public synchronized void saveData(StudentRepository studentRepo, CourseRepository courseRepo) {
        ensureDirectoryExists();
        saveCourses(courseRepo);
        saveStudents(studentRepo);
        saveEnrollments(studentRepo);
    }

    private void saveCourses(CourseRepository courseRepo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(coursesFilePath))) {
            writer.println("CourseCode,CourseName,Department,CreditHours,Instructor,MaxCapacity");
            for (Course c : courseRepo.findAll()) {
                writer.println(String.format("\"%s\",\"%s\",\"%s\",%d,\"%s\",%d",
                        escapeCsv(c.getCourseCode()),
                        escapeCsv(c.getCourseName()),
                        escapeCsv(c.getDepartment().name()),
                        c.getCreditHours(),
                        escapeCsv(c.getInstructor()),
                        c.getMaxCapacity()));
            }
        } catch (IOException e) {
            System.err.println("Error saving courses: " + e.getMessage());
        }
    }

    private void saveStudents(StudentRepository studentRepo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(studentsFilePath))) {
            writer.println("StudentID,FirstName,LastName,Email,Phone,DateOfBirth,Major,Department,EnrollmentYear,Status");
            for (Student s : studentRepo.findAll()) {
                writer.println(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\"",
                        escapeCsv(s.getId()),
                        escapeCsv(s.getFirstName()),
                        escapeCsv(s.getLastName()),
                        escapeCsv(s.getEmail()),
                        escapeCsv(s.getPhone()),
                        s.getDateOfBirth().toString(),
                        escapeCsv(s.getMajor()),
                        escapeCsv(s.getDepartment().name()),
                        s.getEnrollmentYear(),
                        escapeCsv(s.getStatus().name())));
            }
        } catch (IOException e) {
            System.err.println("Error saving students: " + e.getMessage());
        }
    }

    private void saveEnrollments(StudentRepository studentRepo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(enrollmentsFilePath))) {
            writer.println("StudentID,CourseCode,Semester,AcademicYear,Grade,EnrollmentDate");
            for (Student s : studentRepo.findAll()) {
                for (Enrollment e : s.getEnrollments()) {
                    writer.println(String.format("\"%s\",\"%s\",\"%s\",%d,\"%s\",\"%s\"",
                            escapeCsv(e.getStudentId()),
                            escapeCsv(e.getCourseCode()),
                            escapeCsv(e.getSemester()),
                            e.getAcademicYear(),
                            escapeCsv(e.getGrade().getLetter()),
                            e.getEnrollmentDate().toString()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving enrollments: " + e.getMessage());
        }
    }

    /**
     * Seeds initial demo data if running for the first time.
     */
    public void seedSampleData(StudentRepository studentRepo, CourseRepository courseRepo) {
        // Sample Courses
        Course c1 = new Course("CS101", "Introduction to Computer Science", Department.COMPUTER_SCIENCE, 4, "Dr. Alan Turing", 35);
        Course c2 = new Course("CS201", "Data Structures & Algorithms", Department.COMPUTER_SCIENCE, 4, "Dr. Grace Hopper", 30);
        Course c3 = new Course("SE301", "Software Engineering & Architecture", Department.SOFTWARE_ENGINEERING, 3, "Prof. Martin Fowler", 25);
        Course c4 = new Course("DS101", "Introduction to Data Science & ML", Department.DATA_SCIENCE, 3, "Dr. Andrew Ng", 30);
        Course c5 = new Course("MATH201", "Linear Algebra & Discrete Math", Department.MATHEMATICS, 3, "Dr. John von Neumann", 40);
        Course c6 = new Course("BA101", "Principles of Business & Management", Department.BUSINESS_ADMINISTRATION, 3, "Prof. Peter Drucker", 50);

        courseRepo.save(c1);
        courseRepo.save(c2);
        courseRepo.save(c3);
        courseRepo.save(c4);
        courseRepo.save(c5);
        courseRepo.save(c6);

        // Sample Students
        Student s1 = new Student("STU101", "Alice", "Johnson", "alice.johnson@university.edu", "+1-555-0101",
                LocalDate.of(2003, 4, 15), "Artificial Intelligence", Department.COMPUTER_SCIENCE, 2022, StudentStatus.ACTIVE);
        Student s2 = new Student("STU102", "Bob", "Smith", "bob.smith@university.edu", "+1-555-0102",
                LocalDate.of(2002, 8, 22), "Full Stack Engineering", Department.SOFTWARE_ENGINEERING, 2021, StudentStatus.ACTIVE);
        Student s3 = new Student("STU103", "Clara", "Rodriguez", "clara.r@university.edu", "+1-555-0103",
                LocalDate.of(2003, 11, 5), "Big Data Analytics", Department.DATA_SCIENCE, 2022, StudentStatus.ACTIVE);
        Student s4 = new Student("STU104", "David", "Kim", "david.kim@university.edu", "+1-555-0104",
                LocalDate.of(2001, 1, 30), "Applied Mathematics", Department.MATHEMATICS, 2020, StudentStatus.GRADUATED);
        Student s5 = new Student("STU105", "Emma", "Watson", "emma.watson@university.edu", "+1-555-0105",
                LocalDate.of(2004, 6, 18), "Business Analytics", Department.BUSINESS_ADMINISTRATION, 2023, StudentStatus.ACTIVE);

        // Enrollments & Grades
        s1.addEnrollment(new Enrollment("STU101-CS101-Fall2023", "STU101", "CS101", "Fall 2023", 2023, Grade.A_PLUS, LocalDate.of(2023, 9, 1)));
        s1.addEnrollment(new Enrollment("STU101-CS201-Spring2024", "STU101", "CS201", "Spring 2024", 2024, Grade.A, LocalDate.of(2024, 1, 15)));
        s1.addEnrollment(new Enrollment("STU101-DS101-Fall2024", "STU101", "DS101", "Fall 2024", 2024, Grade.A_MINUS, LocalDate.of(2024, 9, 1)));

        s2.addEnrollment(new Enrollment("STU102-CS101-Fall2022", "STU102", "CS101", "Fall 2022", 2022, Grade.B_PLUS, LocalDate.of(2022, 9, 1)));
        s2.addEnrollment(new Enrollment("STU102-SE301-Fall2023", "STU102", "SE301", "Fall 2023", 2023, Grade.A, LocalDate.of(2023, 9, 1)));

        s3.addEnrollment(new Enrollment("STU103-CS101-Fall2023", "STU103", "CS101", "Fall 2023", 2023, Grade.A, LocalDate.of(2023, 9, 1)));
        s3.addEnrollment(new Enrollment("STU103-DS101-Fall2023", "STU103", "DS101", "Fall 2023", 2023, Grade.A_PLUS, LocalDate.of(2023, 9, 1)));
        s3.addEnrollment(new Enrollment("STU103-MATH201-Spring2024", "STU103", "MATH201", "Spring 2024", 2024, Grade.A_MINUS, LocalDate.of(2024, 1, 15)));

        s4.addEnrollment(new Enrollment("STU104-MATH201-Fall2021", "STU104", "MATH201", "Fall 2021", 2021, Grade.A_PLUS, LocalDate.of(2021, 9, 1)));
        s4.addEnrollment(new Enrollment("STU104-CS101-Spring2022", "STU104", "CS101", "Spring 2022", 2022, Grade.A, LocalDate.of(2022, 1, 15)));

        s5.addEnrollment(new Enrollment("STU105-BA101-Fall2023", "STU105", "BA101", "Fall 2023", 2023, Grade.B_PLUS, LocalDate.of(2023, 9, 1)));
        s5.addEnrollment(new Enrollment("STU105-CS101-Fall2024", "STU105", "CS101", "Fall 2024", 2024, Grade.IN_PROGRESS, LocalDate.of(2024, 9, 1)));

        studentRepo.save(s1);
        studentRepo.save(s2);
        studentRepo.save(s3);
        studentRepo.save(s4);
        studentRepo.save(s5);
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace("\"", "\"\"");
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    sb.append('\"');
                    i++; // skip escaped quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString());
        return tokens.toArray(new String[0]);
    }
}
