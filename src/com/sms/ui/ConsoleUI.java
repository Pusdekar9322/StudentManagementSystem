package com.sms.ui;

import com.sms.model.*;
import com.sms.repository.FileStorageService;
import com.sms.repository.StudentRepository;
import com.sms.repository.CourseRepository;
import com.sms.service.AnalyticsService;
import com.sms.service.CourseService;
import com.sms.service.StudentService;
import com.sms.util.Constants;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.*;

/**
 * Interactive Console User Interface for the Student Management System.
 */
public class ConsoleUI {
    private final StudentService studentService;
    private final CourseService courseService;
    private final AnalyticsService analyticsService;
    private final FileStorageService fileStorageService;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final InputValidator input;

    public ConsoleUI(StudentService studentService, CourseService courseService,
                     AnalyticsService analyticsService, FileStorageService fileStorageService,
                     StudentRepository studentRepository, CourseRepository courseRepository,
                     Scanner scanner) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.analyticsService = analyticsService;
        this.fileStorageService = fileStorageService;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.input = new InputValidator(scanner);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printHeader();
            System.out.println("  [1] Student Management");
            System.out.println("  [2] Course Management");
            System.out.println("  [3] Enrollment & Grading");
            System.out.println("  [4] Analytics & Performance");
            System.out.println("  [5] Data Persistence & Reports");
            System.out.println("  [0] Exit Application");
            System.out.println("--------------------------------------------------");

            int choice = input.readInt("Enter your choice (0-5): ", 0, 5);
            System.out.println();

            switch (choice) {
                case 1 -> handleStudentMenu();
                case 2 -> handleCourseMenu();
                case 3 -> handleEnrollmentMenu();
                case 4 -> handleAnalyticsMenu();
                case 5 -> handleDataMenu();
                case 0 -> {
                    System.out.println("Saving system state before exit...");
                    fileStorageService.saveData(studentRepository, courseRepository);
                    System.out.println("Thank you for using " + Constants.APP_NAME + "! Goodbye.");
                    running = false;
                }
            }
            if (running) {
                System.out.println("\nPress Enter to return to main menu...");
                input.readOptionalString("", "");
            }
        }
    }

    private void printHeader() {
        System.out.println("==================================================");
        System.out.println("        STUDENT MANAGEMENT SYSTEM (v" + Constants.APP_VERSION + ")");
        System.out.println("==================================================");
    }

    // ==========================================
    // 1. STUDENT MANAGEMENT
    // ==========================================
    private void handleStudentMenu() {
        System.out.println("--- STUDENT MANAGEMENT ---");
        System.out.println(" [1] Register New Student");
        System.out.println(" [2] List All Students");
        System.out.println(" [3] View Student Profile & Transcript");
        System.out.println(" [4] Update Student Information");
        System.out.println(" [5] Delete Student");
        System.out.println(" [6] Search Students by Name/ID");
        System.out.println(" [7] Filter Students by Department");
        System.out.println(" [8] Filter Students by Status");
        System.out.println(" [9] Sort Student List");
        System.out.println(" [0] Back to Main Menu");

        int choice = input.readInt("Choice: ", 0, 9);
        System.out.println();

        switch (choice) {
            case 1 -> registerNewStudent();
            case 2 -> displayStudentsTable(studentService.getAllStudents());
            case 3 -> viewStudentProfile();
            case 4 -> updateStudentInfo();
            case 5 -> deleteStudent();
            case 6 -> searchStudents();
            case 7 -> filterStudentsByDept();
            case 8 -> filterStudentsByStatus();
            case 9 -> sortStudents();
            case 0 -> {}
        }
    }

    private void registerNewStudent() {
        System.out.println(">> Register New Student:");
        String id = input.readNonEmptyString("Student ID (e.g. STU106): ").toUpperCase();
        if (studentService.getStudentById(id).isPresent()) {
            System.out.println(">> Error: Student ID '" + id + "' already exists!");
            return;
        }

        String firstName = input.readNonEmptyString("First Name: ");
        String lastName = input.readNonEmptyString("Last Name: ");
        String email = input.readEmail("Email Address: ");
        if (studentService.getStudentByEmail(email).isPresent()) {
            System.out.println(">> Error: Email '" + email + "' is already registered!");
            return;
        }

        String phone = input.readPhone("Phone Number: ");
        LocalDate dob = input.readDate("Date of Birth");
        String major = input.readNonEmptyString("Major (e.g. Artificial Intelligence): ");

        Department dept = input.readEnumChoice("Select Department:", Department.class);
        int year = input.readInt("Enrollment Year (e.g. 2024): ", 1990, LocalDate.now().getYear() + 1);
        StudentStatus status = input.readEnumChoice("Select Initial Status:", StudentStatus.class);

        Student student = new Student(id, firstName, lastName, email, phone, dob, major, dept, year, status);
        try {
            studentService.registerStudent(student);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Student registered successfully with ID: " + id);
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void displayStudentsTable(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("(No students found)");
            return;
        }

        Map<String, Course> courseMap = courseService.getCourseMap();
        TablePrinter table = new TablePrinter("ID", "Full Name", "Department", "Major", "Year", "Status", "GPA", "Credits");

        for (Student s : students) {
            double gpa = s.calculateGPA(courseMap);
            int credits = s.getTotalEarnedCredits(courseMap);
            table.addRow(
                    s.getId(),
                    s.getFullName(),
                    s.getDepartment().getCode(),
                    s.getMajor(),
                    String.valueOf(s.getEnrollmentYear()),
                    s.getStatus().getDisplayName(),
                    String.format("%.2f", gpa),
                    String.valueOf(credits)
            );
        }
        table.print();
        System.out.println("Total Students: " + students.size());
    }

    private void viewStudentProfile() {
        String id = input.readNonEmptyString("Enter Student ID: ").toUpperCase();
        Optional<Student> opt = studentService.getStudentById(id);
        if (opt.isEmpty()) {
            System.out.println(">> Student with ID '" + id + "' not found.");
            return;
        }

        System.out.println(analyticsService.generateTranscript(id));
    }

    private void updateStudentInfo() {
        String id = input.readNonEmptyString("Enter Student ID to update: ").toUpperCase();
        Optional<Student> opt = studentService.getStudentById(id);
        if (opt.isEmpty()) {
            System.out.println(">> Student with ID '" + id + "' not found.");
            return;
        }

        Student s = opt.get();
        System.out.println("Updating details for: " + s.getFullName() + " (Press enter to keep current value)");

        String firstName = input.readOptionalString("First Name", s.getFirstName());
        String lastName = input.readOptionalString("Last Name", s.getLastName());
        String email = input.readOptionalString("Email", s.getEmail());
        String phone = input.readOptionalString("Phone", s.getPhone());
        String major = input.readOptionalString("Major", s.getMajor());

        System.out.println("Current Department: " + s.getDepartment().getFullName());
        boolean changeDept = input.readConfirmation("Change Department?");
        Department dept = changeDept ? input.readEnumChoice("Select New Department:", Department.class) : s.getDepartment();

        System.out.println("Current Status: " + s.getStatus().getDisplayName());
        boolean changeStatus = input.readConfirmation("Change Status?");
        StudentStatus status = changeStatus ? input.readEnumChoice("Select New Status:", StudentStatus.class) : s.getStatus();

        Student updated = new Student(s.getId(), firstName, lastName, email, phone, s.getDateOfBirth(), major, dept, s.getEnrollmentYear(), status);
        try {
            studentService.updateStudent(updated);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Student profile updated successfully.");
        } catch (Exception e) {
            System.out.println(">> Error updating student: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        String id = input.readNonEmptyString("Enter Student ID to delete: ").toUpperCase();
        Optional<Student> opt = studentService.getStudentById(id);
        if (opt.isEmpty()) {
            System.out.println(">> Student with ID '" + id + "' not found.");
            return;
        }

        Student s = opt.get();
        System.out.println("Selected Student: " + s.getFullName() + " (" + s.getId() + ")");
        boolean confirm = input.readConfirmation("Are you sure you want to permanently delete this student?");
        if (confirm) {
            studentService.deleteStudent(id);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Student deleted.");
        } else {
            System.out.println(">> Deletion cancelled.");
        }
    }

    private void searchStudents() {
        String query = input.readNonEmptyString("Enter name or ID substring: ");
        List<Student> results = studentService.searchStudents(query);
        displayStudentsTable(results);
    }

    private void filterStudentsByDept() {
        Department dept = input.readEnumChoice("Select Department to filter by:", Department.class);
        List<Student> results = studentService.filterByDepartment(dept);
        displayStudentsTable(results);
    }

    private void filterStudentsByStatus() {
        StudentStatus status = input.readEnumChoice("Select Status to filter by:", StudentStatus.class);
        List<Student> results = studentService.filterByStatus(status);
        displayStudentsTable(results);
    }

    private void sortStudents() {
        System.out.println("Sort by:");
        System.out.println(" [1] Name (A-Z)");
        System.out.println(" [2] Name (Z-A)");
        System.out.println(" [3] ID (Ascending)");
        System.out.println(" [4] GPA (Highest to Lowest)");
        System.out.println(" [5] GPA (Lowest to Highest)");
        System.out.println(" [6] Enrollment Year (Newest first)");

        int choice = input.readInt("Choice (1-6): ", 1, 6);
        String criteria = switch (choice) {
            case 1 -> "NAME_ASC";
            case 2 -> "NAME_DESC";
            case 3 -> "ID_ASC";
            case 4 -> "GPA_DESC";
            case 5 -> "GPA_ASC";
            case 6 -> "YEAR_DESC";
            default -> "ID_ASC";
        };

        Map<String, Course> courseMap = courseService.getCourseMap();
        List<Student> sorted = studentService.sortStudents(studentService.getAllStudents(), criteria, courseMap);
        displayStudentsTable(sorted);
    }

    // ==========================================
    // 2. COURSE MANAGEMENT
    // ==========================================
    private void handleCourseMenu() {
        System.out.println("--- COURSE MANAGEMENT ---");
        System.out.println(" [1] Add New Course");
        System.out.println(" [2] List All Courses");
        System.out.println(" [3] Update Course Details");
        System.out.println(" [4] Delete Course");
        System.out.println(" [5] View Course Roster (Enrolled Students)");
        System.out.println(" [6] Search Courses");
        System.out.println(" [0] Back to Main Menu");

        int choice = input.readInt("Choice: ", 0, 6);
        System.out.println();

        switch (choice) {
            case 1 -> addNewCourse();
            case 2 -> displayCoursesTable(courseService.getAllCourses());
            case 3 -> updateCourseDetails();
            case 4 -> deleteCourse();
            case 5 -> viewCourseRoster();
            case 6 -> searchCourses();
            case 0 -> {}
        }
    }

    private void addNewCourse() {
        System.out.println(">> Add New Course:");
        String code = input.readNonEmptyString("Course Code (e.g. CS305): ").toUpperCase();
        if (courseService.getCourseByCode(code).isPresent()) {
            System.out.println(">> Error: Course code '" + code + "' already exists!");
            return;
        }

        String name = input.readNonEmptyString("Course Name / Title: ");
        Department dept = input.readEnumChoice("Department:", Department.class);
        int credits = input.readInt("Credit Hours (1-6): ", 1, 6);
        String instructor = input.readNonEmptyString("Instructor Name: ");
        int capacity = input.readInt("Max Student Capacity (1-300): ", 1, 300);

        Course course = new Course(code, name, dept, credits, instructor, capacity);
        try {
            courseService.addCourse(course);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Course " + code + " added successfully.");
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void displayCoursesTable(List<Course> courses) {
        if (courses.isEmpty()) {
            System.out.println("(No courses available)");
            return;
        }

        TablePrinter table = new TablePrinter("Course Code", "Course Name", "Department", "Credits", "Instructor", "Enrollment / Capacity");
        for (Course c : courses) {
            int enrolled = courseService.getEnrollmentCount(c.getCourseCode());
            table.addRow(
                    c.getCourseCode(),
                    c.getCourseName(),
                    c.getDepartment().getCode(),
                    String.valueOf(c.getCreditHours()),
                    c.getInstructor(),
                    enrolled + " / " + c.getMaxCapacity()
            );
        }
        table.print();
        System.out.println("Total Courses: " + courses.size());
    }

    private void updateCourseDetails() {
        String code = input.readNonEmptyString("Enter Course Code to update: ").toUpperCase();
        Optional<Course> opt = courseService.getCourseByCode(code);
        if (opt.isEmpty()) {
            System.out.println(">> Course '" + code + "' not found.");
            return;
        }

        Course c = opt.get();
        System.out.println("Updating Course: " + c.getCourseCode() + " - " + c.getCourseName());

        String name = input.readOptionalString("Course Name", c.getCourseName());
        String instructor = input.readOptionalString("Instructor", c.getInstructor());
        int credits = input.readInt("Credit Hours (1-6) [" + c.getCreditHours() + "]: ", 1, 6);
        int cap = input.readInt("Max Capacity (1-300) [" + c.getMaxCapacity() + "]: ", 1, 300);

        Course updated = new Course(c.getCourseCode(), name, c.getDepartment(), credits, instructor, cap);
        try {
            courseService.updateCourse(updated);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Course updated successfully.");
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void deleteCourse() {
        String code = input.readNonEmptyString("Enter Course Code to delete: ").toUpperCase();
        Optional<Course> opt = courseService.getCourseByCode(code);
        if (opt.isEmpty()) {
            System.out.println(">> Course '" + code + "' not found.");
            return;
        }

        int enrolled = courseService.getEnrollmentCount(code);
        if (enrolled > 0) {
            System.out.printf(">> WARNING: %d student(s) currently enrolled in %s.%n", enrolled, code);
        }

        boolean confirm = input.readConfirmation("Are you sure you want to delete course " + code + "?");
        if (confirm) {
            courseService.deleteCourse(code);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Course deleted.");
        }
    }

    private void viewCourseRoster() {
        String code = input.readNonEmptyString("Enter Course Code: ").toUpperCase();
        Optional<Course> opt = courseService.getCourseByCode(code);
        if (opt.isEmpty()) {
            System.out.println(">> Course '" + code + "' not found.");
            return;
        }

        Course c = opt.get();
        System.out.println("=== ROSTER FOR " + c.getCourseCode() + ": " + c.getCourseName() + " ===");
        System.out.println("Instructor: " + c.getInstructor() + " | Credits: " + c.getCreditHours());

        List<Student> enrolled = courseService.getEnrolledStudents(code);
        if (enrolled.isEmpty()) {
            System.out.println("(No students currently enrolled)");
            return;
        }

        TablePrinter table = new TablePrinter("Student ID", "Name", "Department", "Semester", "Grade");
        for (Student s : enrolled) {
            for (Enrollment e : s.getEnrollments()) {
                if (e.getCourseCode().equalsIgnoreCase(code)) {
                    table.addRow(s.getId(), s.getFullName(), s.getDepartment().getCode(), e.getSemester(), e.getGrade().getLetter());
                }
            }
        }
        table.print();
        System.out.println("Total Enrolled: " + enrolled.size() + " / " + c.getMaxCapacity());
    }

    private void searchCourses() {
        String query = input.readNonEmptyString("Enter course name, code or instructor: ");
        List<Course> results = courseService.searchCourses(query);
        displayCoursesTable(results);
    }

    // ==========================================
    // 3. ENROLLMENT & GRADING
    // ==========================================
    private void handleEnrollmentMenu() {
        System.out.println("--- ENROLLMENT & GRADING ---");
        System.out.println(" [1] Enroll Student in Course");
        System.out.println(" [2] Drop Student from Course");
        System.out.println(" [3] Assign / Update Course Grade");
        System.out.println(" [4] View Student Transcript");
        System.out.println(" [0] Back to Main Menu");

        int choice = input.readInt("Choice: ", 0, 4);
        System.out.println();

        switch (choice) {
            case 1 -> enrollStudent();
            case 2 -> dropStudentCourse();
            case 3 -> assignGrade();
            case 4 -> viewStudentProfile();
            case 0 -> {}
        }
    }

    private void enrollStudent() {
        String studentId = input.readNonEmptyString("Student ID: ").toUpperCase();
        String courseCode = input.readNonEmptyString("Course Code: ").toUpperCase();
        String semester = input.readNonEmptyString("Semester (e.g. Fall 2024, Spring 2025): ");
        int year = input.readInt("Academic Year: ", 2000, 2050);

        try {
            courseService.enrollStudentInCourse(studentId, courseCode, semester, year);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Student " + studentId + " successfully enrolled in " + courseCode + " (" + semester + ").");
        } catch (Exception e) {
            System.out.println(">> Enrollment Failed: " + e.getMessage());
        }
    }

    private void dropStudentCourse() {
        String studentId = input.readNonEmptyString("Student ID: ").toUpperCase();
        String courseCode = input.readNonEmptyString("Course Code: ").toUpperCase();
        String semester = input.readOptionalString("Semester (leave blank for all)", null);

        try {
            boolean dropped = courseService.dropStudentFromCourse(studentId, courseCode, semester);
            if (dropped) {
                fileStorageService.saveData(studentRepository, courseRepository);
                System.out.println(">> SUCCESS: Course dropped for student " + studentId + ".");
            } else {
                System.out.println(">> No matching enrollment found.");
            }
        } catch (Exception e) {
            System.out.println(">> Error: " + e.getMessage());
        }
    }

    private void assignGrade() {
        String studentId = input.readNonEmptyString("Student ID: ").toUpperCase();
        String courseCode = input.readNonEmptyString("Course Code: ").toUpperCase();
        String semester = input.readOptionalString("Semester (leave blank to match any)", null);

        Grade grade = input.readEnumChoice("Select Grade to Assign:", Grade.class);

        try {
            courseService.assignGrade(studentId, courseCode, semester, grade);
            fileStorageService.saveData(studentRepository, courseRepository);
            System.out.println(">> SUCCESS: Grade " + grade.getLetter() + " (" + grade.getGradePoint() + " pts) assigned to " + studentId + " for " + courseCode + ".");
        } catch (Exception e) {
            System.out.println(">> Error assigning grade: " + e.getMessage());
        }
    }

    // ==========================================
    // 4. ANALYTICS & DEAN'S LIST
    // ==========================================
    private void handleAnalyticsMenu() {
        System.out.println("--- ANALYTICS & PERFORMANCE ---");
        System.out.println(" [1] System Summary & Statistics");
        System.out.println(" [2] Dean's List (Top Performers by GPA)");
        System.out.println(" [3] Department-wise Average GPA");
        System.out.println(" [0] Back to Main Menu");

        int choice = input.readInt("Choice: ", 0, 3);
        System.out.println();

        switch (choice) {
            case 1 -> showSystemStats();
            case 2 -> showDeansList();
            case 3 -> showDepartmentAverages();
            case 0 -> {}
        }
    }

    private void showSystemStats() {
        Map<String, Object> stats = analyticsService.getSystemStatistics();
        System.out.println("==================================================");
        System.out.println("            INSTITUTIONAL STATISTICS              ");
        System.out.println("==================================================");
        System.out.println(" Total Registered Students : " + stats.get("totalStudents"));
        System.out.println(" Active Students           : " + stats.get("activeStudents"));
        System.out.println(" Graduated Students        : " + stats.get("graduatedStudents"));
        System.out.println(" Total Courses Offered     : " + stats.get("totalCourses"));
        System.out.println(" Total Course Enrollments  : " + stats.get("totalEnrollments"));
        System.out.println(" Overall Institutional GPA : " + stats.get("averageGPA") + " / 4.00");
        System.out.println("==================================================");
    }

    private void showDeansList() {
        int count = input.readInt("How many top students to display (1-20)? ", 1, 20);
        List<Student> deansList = analyticsService.getDeansList(count);

        if (deansList.isEmpty()) {
            System.out.println("(No active students with grades available)");
            return;
        }

        System.out.println("==================================================");
        System.out.println("             HONORS / DEAN'S LIST                 ");
        System.out.println("==================================================");

        Map<String, Course> courseMap = courseService.getCourseMap();
        TablePrinter table = new TablePrinter("Rank", "Student ID", "Student Name", "Department", "Earned Credits", "CGPA");

        int rank = 1;
        for (Student s : deansList) {
            table.addRow(
                    "#" + rank++,
                    s.getId(),
                    s.getFullName(),
                    s.getDepartment().getCode(),
                    String.valueOf(s.getTotalEarnedCredits(courseMap)),
                    String.format("%.2f", s.calculateGPA(courseMap))
            );
        }
        table.print();
    }

    private void showDepartmentAverages() {
        Map<Department, Double> deptAverages = analyticsService.getAverageGpaByDepartment();
        System.out.println("==================================================");
        System.out.println("           AVERAGE GPA BY DEPARTMENT              ");
        System.out.println("==================================================");

        TablePrinter table = new TablePrinter("Code", "Department Name", "Average GPA");
        deptAverages.forEach((dept, avg) -> {
            table.addRow(dept.getCode(), dept.getFullName(), String.format("%.2f / 4.00", avg));
        });
        table.print();
    }

    // ==========================================
    // 5. DATA PERSISTENCE & EXPORTS
    // ==========================================
    private void handleDataMenu() {
        System.out.println("--- DATA PERSISTENCE & EXPORT ---");
        System.out.println(" [1] Export Student Transcript to Text File");
        System.out.println(" [2] Export All Students to CSV Summary");
        System.out.println(" [3] Force Save All Data to Disk");
        System.out.println(" [4] Reload All Data from Disk");
        System.out.println(" [0] Back to Main Menu");

        int choice = input.readInt("Choice: ", 0, 4);
        System.out.println();

        switch (choice) {
            case 1 -> exportTranscript();
            case 2 -> exportStudentsSummaryCsv();
            case 3 -> {
                fileStorageService.saveData(studentRepository, courseRepository);
                System.out.println(">> SUCCESS: All data successfully saved to CSV files in data/ directory.");
            }
            case 4 -> {
                studentRepository.clear();
                courseRepository.clear();
                fileStorageService.loadData(studentRepository, courseRepository);
                System.out.println(">> SUCCESS: Data reloaded from disk.");
            }
            case 0 -> {}
        }
    }

    private void exportTranscript() {
        String id = input.readNonEmptyString("Enter Student ID: ").toUpperCase();
        if (studentService.getStudentById(id).isEmpty()) {
            System.out.println(">> Student '" + id + "' not found.");
            return;
        }

        String defaultFilename = "data/transcript_" + id + ".txt";
        String filename = input.readOptionalString("Output file path", defaultFilename);

        boolean ok = analyticsService.exportTranscriptToFile(id, filename);
        if (ok) {
            System.out.println(">> SUCCESS: Transcript saved to: " + filename);
        } else {
            System.out.println(">> Failed to export transcript.");
        }
    }

    private void exportStudentsSummaryCsv() {
        String filename = input.readOptionalString("Output CSV file path", "data/students_summary_export.csv");
        Map<String, Course> courseMap = courseService.getCourseMap();

        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            out.println("ID,FullName,Email,Phone,Department,Major,EnrollmentYear,Status,GPA,EarnedCredits");
            for (Student s : studentService.getAllStudents()) {
                out.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,\"%s\",%.2f,%d%n",
                        s.getId(), s.getFullName(), s.getEmail(), s.getPhone(),
                        s.getDepartment().getFullName(), s.getMajor(), s.getEnrollmentYear(),
                        s.getStatus().name(), s.calculateGPA(courseMap), s.getTotalEarnedCredits(courseMap));
            }
            System.out.println(">> SUCCESS: Summary exported to: " + filename);
        } catch (Exception e) {
            System.out.println(">> Export failed: " + e.getMessage());
        }
    }
}
