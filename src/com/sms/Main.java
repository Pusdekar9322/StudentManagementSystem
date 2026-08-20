package com.sms;

import com.sms.repository.CourseRepository;
import com.sms.repository.FileStorageService;
import com.sms.repository.InMemoryCourseRepository;
import com.sms.repository.InMemoryStudentRepository;
import com.sms.repository.StudentRepository;
import com.sms.service.AnalyticsService;
import com.sms.service.CourseService;
import com.sms.service.StudentService;
import com.sms.ui.ConsoleUI;

import java.util.Scanner;

/**
 * Application Entry Point.
 */
public class Main {
    public static void main(String[] args) {
        // Initialize Repositories
        StudentRepository studentRepository = new InMemoryStudentRepository();
        CourseRepository courseRepository = new InMemoryCourseRepository();

        // Initialize Storage Service & Load Persistent Data
        FileStorageService fileStorageService = new FileStorageService();
        fileStorageService.loadData(studentRepository, courseRepository);

        // Initialize Business Services
        StudentService studentService = new StudentService(studentRepository, fileStorageService);
        CourseService courseService = new CourseService(courseRepository, studentRepository, fileStorageService);
        AnalyticsService analyticsService = new AnalyticsService(studentRepository, courseRepository);

        // Register Shutdown Hook to auto-save state
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                fileStorageService.saveData(studentRepository, courseRepository);
            } catch (Exception ignored) {
            }
        }));

        // Launch UI
        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleUI ui = new ConsoleUI(
                    studentService,
                    courseService,
                    analyticsService,
                    fileStorageService,
                    studentRepository,
                    courseRepository,
                    scanner
            );
            ui.start();
        }
    }
}
