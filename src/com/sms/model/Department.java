package com.sms.model;

/**
 * Academic departments in the institution.
 */
public enum Department {
    COMPUTER_SCIENCE("Computer Science", "CS"),
    INFORMATION_TECHNOLOGY("Information Technology", "IT"),
    SOFTWARE_ENGINEERING("Software Engineering", "SE"),
    ELECTRICAL_ENGINEERING("Electrical Engineering", "EE"),
    MECHANICAL_ENGINEERING("Mechanical Engineering", "ME"),
    CIVIL_ENGINEERING("Civil Engineering", "CE"),
    BUSINESS_ADMINISTRATION("Business Administration", "BA"),
    MATHEMATICS("Mathematics", "MATH"),
    PHYSICS("Physics", "PHYS"),
    DATA_SCIENCE("Data Science", "DS");

    private final String fullName;
    private final String code;

    Department(String fullName, String code) {
        this.fullName = fullName;
        this.code = code;
    }

    public String getFullName() {
        return fullName;
    }

    public String getCode() {
        return code;
    }

    public static Department fromString(String text) {
        if (text == null || text.isBlank()) return COMPUTER_SCIENCE;
        for (Department dept : Department.values()) {
            if (dept.name().equalsIgnoreCase(text.trim()) ||
                dept.fullName.equalsIgnoreCase(text.trim()) ||
                dept.code.equalsIgnoreCase(text.trim())) {
                return dept;
            }
        }
        return COMPUTER_SCIENCE;
    }
}
