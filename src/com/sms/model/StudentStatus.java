package com.sms.model;

/**
 * Represents the current enrollment status of a student.
 */
public enum StudentStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    GRADUATED("Graduated"),
    SUSPENDED("Suspended"),
    ON_LEAVE("On Leave");

    private final String displayName;

    StudentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static StudentStatus fromString(String text) {
        if (text == null) return ACTIVE;
        for (StudentStatus status : StudentStatus.values()) {
            if (status.name().equalsIgnoreCase(text.trim()) || status.displayName.equalsIgnoreCase(text.trim())) {
                return status;
            }
        }
        return ACTIVE;
    }
}
