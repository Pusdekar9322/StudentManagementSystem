package com.sms.util;

/**
 * System-wide constants.
 */
public final class Constants {
    private Constants() {}

    public static final String APP_NAME = "Student Management System";
    public static final String APP_VERSION = "2.0.0";
    public static final String DATA_DIR = "data";
    public static final String STUDENTS_FILE = "data/students.csv";
    public static final String COURSES_FILE = "data/courses.csv";
    public static final String ENROLLMENTS_FILE = "data/enrollments.csv";

    // ANSI Colors for Console UI
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";
    public static final String ANSI_BOLD = "\u001B[1m";
}
