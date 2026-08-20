package com.sms.model;

/**
 * Standard 4.0 GPA scale grading system.
 */
public enum Grade {
    A_PLUS("A+", 4.0, "Outstanding", 95, 100),
    A("A", 4.0, "Excellent", 90, 94),
    A_MINUS("A-", 3.7, "Very Good", 85, 89),
    B_PLUS("B+", 3.3, "Good", 80, 84),
    B("B", 3.0, "Above Average", 75, 79),
    B_MINUS("B-", 2.7, "Average", 70, 74),
    C_PLUS("C+", 2.3, "Below Average", 65, 69),
    C("C", 2.0, "Satisfactory", 60, 64),
    D("D", 1.0, "Pass", 50, 59),
    F("F", 0.0, "Fail", 0, 49),
    IN_PROGRESS("IP", -1.0, "In Progress", -1, -1);

    private final String letter;
    private final double gradePoint;
    private final String description;
    private final int minScore;
    private final int maxScore;

    Grade(String letter, double gradePoint, String description, int minScore, int maxScore) {
        this.letter = letter;
        this.gradePoint = gradePoint;
        this.description = description;
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    public String getLetter() {
        return letter;
    }

    public double getGradePoint() {
        return gradePoint;
    }

    public String getDescription() {
        return description;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public boolean isGraded() {
        return this != IN_PROGRESS && gradePoint >= 0;
    }

    public boolean isPassing() {
        return isGraded() && gradePoint >= 1.0;
    }

    public static Grade fromLetter(String letter) {
        if (letter == null || letter.isBlank()) return IN_PROGRESS;
        String clean = letter.trim().toUpperCase();
        for (Grade g : Grade.values()) {
            if (g.letter.equalsIgnoreCase(clean) || g.name().equalsIgnoreCase(clean)) {
                return g;
            }
        }
        return IN_PROGRESS;
    }

    public static Grade fromScore(double score) {
        if (score < 0 || score > 100) return IN_PROGRESS;
        if (score >= 95) return A_PLUS;
        if (score >= 90) return A;
        if (score >= 85) return A_MINUS;
        if (score >= 80) return B_PLUS;
        if (score >= 75) return B;
        if (score >= 70) return B_MINUS;
        if (score >= 65) return C_PLUS;
        if (score >= 60) return C;
        if (score >= 50) return D;
        return F;
    }
}
