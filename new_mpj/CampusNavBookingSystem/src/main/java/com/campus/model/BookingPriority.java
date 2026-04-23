package com.campus.model;

public enum BookingPriority {
    STUDENT_PRACTICE(1, "Student Practice"),
    CLUB_ACTIVITY(2, "Club Activity"),
    FACULTY_LECTURE(3, "Faculty Lecture"),
    EXAMINATION(4, "Examination");

    private final int level;
    private final String displayName;

    BookingPriority(int level, String displayName) {
        this.level = level;
        this.displayName = displayName;
    }

    public int getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }
}
