package com.sms.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Validation utilities for student, course, and enrollment data.
 */
public final class ValidationUtils {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s\\-\\(\\)]{7,20}$");
    private static final Pattern COURSE_CODE_PATTERN = Pattern.compile("^[A-Za-z]{2,6}\\s?[0-9]{3,4}$");
    private static final Pattern ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{2,20}$");

    private ValidationUtils() {}

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidCourseCode(String code) {
        return code != null && COURSE_CODE_PATTERN.matcher(code.trim()).matches();
    }

    public static boolean isValidId(String id) {
        return id != null && ID_PATTERN.matcher(id.trim()).matches();
    }

    public static boolean isNonEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidYear(int year) {
        int currentYear = LocalDate.now().getYear();
        return year >= 1950 && year <= (currentYear + 5);
    }

    public static boolean isValidCreditHours(int credits) {
        return credits >= 1 && credits <= 12;
    }

    public static boolean isValidCapacity(int capacity) {
        return capacity >= 1 && capacity <= 1000;
    }
}
