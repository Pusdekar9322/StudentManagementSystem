package com.sms;

import com.sms.model.*;
import com.sms.repository.*;
import com.sms.service.*;
import com.sms.util.ValidationUtils;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Automated Verification and Unit Tests for Student Management System.
 */
public class StudentManagementSystemTest {

    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  RUNNING AUTOMATED TEST SUITE FOR SMS (JAVA 22)  ");
        System.out.println("==================================================");

        testValidationUtils();
        testStudentCrudAndBusinessRules();
        testCourseCrudAndCapacityLimits();
        testEnrollmentAndGradingLogic();
        testGpaCalculation();
        testAnalyticsAndDeansList();
        testFilePersistenceAndReload();

        System.out.println("==================================================");
        System.out.printf("  TEST RESULTS: %d PASSED, %d FAILED%n", passedTests, failedTests);
        System.out.println("==================================================");

        if (failedTests > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            System.out.println(" [PASS] " + testName);
            passedTests++;
        } else {
            System.err.println(" [FAIL] " + testName);
            failedTests++;
        }
    }

    private static void assertEquals(String testName, Object expected, Object actual) {
        boolean match = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        if (match) {
            System.out.println(" [PASS] " + testName);
            passedTests++;
        } else {
            System.err.printf(" [FAIL] %s - Expected: %s, Actual: %s%n", testName, expected, actual);
            failedTests++;
        }
    }

    private static void testValidationUtils() {
        System.out.println("\n--- Testing ValidationUtils ---");
        assertTrue("Valid email format accepted", ValidationUtils.isValidEmail("john.doe@university.edu"));
        assertTrue("Invalid email format rejected", !ValidationUtils.isValidEmail("invalid-email"));
        assertTrue("Valid phone number accepted", ValidationUtils.isValidPhone("+1-555-1234567"));
        assertTrue("Invalid phone number rejected", !ValidationUtils.isValidPhone("abc-none"));
        assertTrue("Valid course code accepted", ValidationUtils.isValidCourseCode("CS101"));
        assertTrue("Invalid course code rejected", !ValidationUtils.isValidCourseCode("INVALIDLONGCODE123456"));
    }

    private static void testStudentCrudAndBusinessRules() {
        System.out.println("\n--- Testing Student CRUD & Business Rules ---");
        StudentRepository studentRepo = new InMemoryStudentRepository();
        StudentService studentService = new StudentService(studentRepo, null);

        Student s = new Student("TEST01", "John", "Doe", "john.doe@test.edu", "+1-555-0001",
                LocalDate.of(2002, 5, 20), "Computer Science", Department.COMPUTER_SCIENCE, 2022, StudentStatus.ACTIVE);

        studentService.registerStudent(s);
        assertEquals("Student saved and retrievable by ID", true, studentService.getStudentById("TEST01").isPresent());

        // Duplicate ID prevention
        boolean duplicateIdFailed = false;
        try {
            studentService.registerStudent(new Student("TEST01", "Jane", "Doe", "jane.doe@test.edu", "+1-555-0002",
                    LocalDate.of(2002, 5, 20), "Math", Department.MATHEMATICS, 2022, StudentStatus.ACTIVE));
        } catch (IllegalArgumentException e) {
            duplicateIdFailed = true;
        }
        assertTrue("Duplicate Student ID registration throws exception", duplicateIdFailed);

        // Update Student
        Student updateObj = new Student("TEST01", "Jonathan", "Doe", "john.doe@test.edu", "+1-555-0001",
                LocalDate.of(2002, 5, 20), "Artificial Intelligence", Department.COMPUTER_SCIENCE, 2022, StudentStatus.ACTIVE);
        studentService.updateStudent(updateObj);

        Optional<Student> updatedOpt = studentService.getStudentById("TEST01");
        assertTrue("Student name updated successfully", updatedOpt.isPresent() && updatedOpt.get().getFirstName().equals("Jonathan"));
        assertTrue("Student major updated successfully", updatedOpt.isPresent() && updatedOpt.get().getMajor().equals("Artificial Intelligence"));

        // Delete Student
        boolean deleted = studentService.deleteStudent("TEST01");
        assertTrue("Student deleted successfully", deleted);
        assertTrue("Student no longer exists in repository", studentService.getStudentById("TEST01").isEmpty());
    }

    private static void testCourseCrudAndCapacityLimits() {
        System.out.println("\n--- Testing Course CRUD & Capacity Limits ---");
        CourseRepository courseRepo = new InMemoryCourseRepository();
        StudentRepository studentRepo = new InMemoryStudentRepository();
        CourseService courseService = new CourseService(courseRepo, studentRepo, null);

        Course c = new Course("CS101", "Intro to CS", Department.COMPUTER_SCIENCE, 4, "Dr. Turing", 2);
        courseService.addCourse(c);

        assertEquals("Course created and retrievable", true, courseService.getCourseByCode("CS101").isPresent());

        // Register 2 students
        Student s1 = new Student("S1", "Alice", "A", "s1@test.edu", "+1-555-1111", LocalDate.of(2003, 1, 1), "CS", Department.COMPUTER_SCIENCE, 2023, StudentStatus.ACTIVE);
        Student s2 = new Student("S2", "Bob", "B", "s2@test.edu", "+1-555-2222", LocalDate.of(2003, 1, 1), "CS", Department.COMPUTER_SCIENCE, 2023, StudentStatus.ACTIVE);
        Student s3 = new Student("S3", "Charlie", "C", "s3@test.edu", "+1-555-3333", LocalDate.of(2003, 1, 1), "CS", Department.COMPUTER_SCIENCE, 2023, StudentStatus.ACTIVE);
        studentRepo.save(s1);
        studentRepo.save(s2);
        studentRepo.save(s3);

        courseService.enrollStudentInCourse("S1", "CS101", "Fall 2024", 2024);
        courseService.enrollStudentInCourse("S2", "CS101", "Fall 2024", 2024);

        assertEquals("Enrollment count matches capacity (2)", 2, courseService.getEnrollmentCount("CS101"));

        // Third enrollment should exceed capacity
        boolean capacityCheckTriggered = false;
        try {
            courseService.enrollStudentInCourse("S3", "CS101", "Fall 2024", 2024);
        } catch (IllegalStateException e) {
            capacityCheckTriggered = true;
        }
        assertTrue("Course capacity limit enforced properly", capacityCheckTriggered);

        // Duplicate enrollment check
        boolean duplicateEnrollmentPrevented = false;
        try {
            courseService.enrollStudentInCourse("S1", "CS101", "Fall 2024", 2024);
        } catch (IllegalArgumentException e) {
            duplicateEnrollmentPrevented = true;
        }
        assertTrue("Duplicate enrollment in same semester prevented", duplicateEnrollmentPrevented);
    }

    private static void testEnrollmentAndGradingLogic() {
        System.out.println("\n--- Testing Grading Logic ---");
        CourseRepository courseRepo = new InMemoryCourseRepository();
        StudentRepository studentRepo = new InMemoryStudentRepository();
        CourseService courseService = new CourseService(courseRepo, studentRepo, null);

        Course c = new Course("SE201", "OOP with Java", Department.SOFTWARE_ENGINEERING, 4, "Dr. Gosling", 30);
        courseRepo.save(c);

        Student s = new Student("S10", "Elena", "R", "elena@test.edu", "+1-555-7777", LocalDate.of(2003, 3, 3), "SE", Department.SOFTWARE_ENGINEERING, 2023, StudentStatus.ACTIVE);
        studentRepo.save(s);

        courseService.enrollStudentInCourse("S10", "SE201", "Fall 2024", 2024);

        courseService.assignGrade("S10", "SE201", "Fall 2024", Grade.A);

        Enrollment e = s.getEnrollments().get(0);
        assertEquals("Grade assigned successfully", Grade.A, e.getGrade());
        assertEquals("Grade points mapped correctly (4.0)", 4.0, e.getGrade().getGradePoint());
    }

    private static void testGpaCalculation() {
        System.out.println("\n--- Testing GPA & CGPA Calculation ---");
        Course c1 = new Course("CS101", "Intro CS", Department.COMPUTER_SCIENCE, 4, "Turing", 30);
        Course c2 = new Course("MATH101", "Calculus", Department.MATHEMATICS, 3, "Newton", 30);
        Course c3 = new Course("ENG101", "English", Department.BUSINESS_ADMINISTRATION, 2, "Shakespeare", 30);

        Map<String, Course> courseMap = Map.of(
                "CS101", c1,
                "MATH101", c2,
                "ENG101", c3
        );

        Student student = new Student("S100", "Top", "Student", "top@test.edu", "+1-555-9999",
                LocalDate.of(2003, 1, 1), "CS", Department.COMPUTER_SCIENCE, 2023, StudentStatus.ACTIVE);

        // Enrollments:
        // CS101: 4 credits * 4.0 (A) = 16.0
        // MATH101: 3 credits * 3.0 (B) = 9.0
        // ENG101: 2 credits * 2.0 (C) = 4.0
        // Total points = 29.0 / 9 credits = 3.22
        student.addEnrollment(new Enrollment("S100-CS101-Fall2023", "S100", "CS101", "Fall 2023", 2023, Grade.A, LocalDate.now()));
        student.addEnrollment(new Enrollment("S100-MATH101-Fall2023", "S100", "MATH101", "Fall 2023", 2023, Grade.B, LocalDate.now()));
        student.addEnrollment(new Enrollment("S100-ENG101-Fall2023", "S100", "ENG101", "Fall 2023", 2023, Grade.C, LocalDate.now()));

        double expectedGpa = 3.22;
        double actualGpa = student.calculateGPA(courseMap);
        assertEquals("Weighted GPA calculated accurately (3.22)", expectedGpa, actualGpa);
        assertEquals("Earned credits calculated accurately (9)", 9, student.getTotalEarnedCredits(courseMap));
    }

    private static void testAnalyticsAndDeansList() {
        System.out.println("\n--- Testing Analytics & Dean's List ---");
        StudentRepository studentRepo = new InMemoryStudentRepository();
        CourseRepository courseRepo = new InMemoryCourseRepository();

        Course c = new Course("CS101", "Intro CS", Department.COMPUTER_SCIENCE, 4, "Turing", 30);
        courseRepo.save(c);

        Student s1 = new Student("A1", "Alpha", "One", "a1@test.edu", "+1-555-001", LocalDate.of(2003, 1, 1), "CS", Department.COMPUTER_SCIENCE, 2023, StudentStatus.ACTIVE);
        s1.addEnrollment(new Enrollment("A1-CS101", "A1", "CS101", "Fall 2023", 2023, Grade.A_PLUS, LocalDate.now()));

        Student s2 = new Student("A2", "Beta", "Two", "a2@test.edu", "+1-555-002", LocalDate.of(2003, 1, 1), "CS", Department.COMPUTER_SCIENCE, 2023, StudentStatus.ACTIVE);
        s2.addEnrollment(new Enrollment("A2-CS101", "A2", "CS101", "Fall 2023", 2023, Grade.B, LocalDate.now()));

        studentRepo.save(s1);
        studentRepo.save(s2);

        AnalyticsService analyticsService = new AnalyticsService(studentRepo, courseRepo);
        List<Student> deansList = analyticsService.getDeansList(1);

        assertEquals("Dean's list returns 1 student", 1, deansList.size());
        assertEquals("Top student is Alpha One", "A1", deansList.get(0).getId());

        String transcript = analyticsService.generateTranscript("A1");
        assertTrue("Transcript contains student name", transcript.contains("Alpha One"));
        assertTrue("Transcript contains GPA", transcript.contains("4.00"));
    }

    private static void testFilePersistenceAndReload() {
        System.out.println("\n--- Testing File Persistence & Reload ---");
        String testDir = "data/test_persistence";
        String testStudents = testDir + "/students.csv";
        String testCourses = testDir + "/courses.csv";
        String testEnrollments = testDir + "/enrollments.csv";

        FileStorageService storage = new FileStorageService(testDir, testStudents, testCourses, testEnrollments);
        StudentRepository sRepo1 = new InMemoryStudentRepository();
        CourseRepository cRepo1 = new InMemoryCourseRepository();

        // Seed data and save
        storage.seedSampleData(sRepo1, cRepo1);
        storage.saveData(sRepo1, cRepo1);

        assertTrue("Courses CSV created", new File(testCourses).exists());
        assertTrue("Students CSV created", new File(testStudents).exists());
        assertTrue("Enrollments CSV created", new File(testEnrollments).exists());

        // Reload into brand new repositories
        StudentRepository sRepo2 = new InMemoryStudentRepository();
        CourseRepository cRepo2 = new InMemoryCourseRepository();
        storage.loadData(sRepo2, cRepo2);

        assertEquals("Reloaded student count matches seeded count", 5, sRepo2.count());
        assertEquals("Reloaded course count matches seeded count", 6, cRepo2.count());

        Optional<Student> alice = sRepo2.findById("STU101");
        assertTrue("Alice reloaded with enrollments", alice.isPresent() && alice.get().getEnrollments().size() == 3);

        // Clean up test files
        new File(testEnrollments).delete();
        new File(testStudents).delete();
        new File(testCourses).delete();
        new File(testDir).delete();
    }
}
