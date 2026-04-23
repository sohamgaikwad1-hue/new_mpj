package com.campus.service;

import com.campus.model.BookingPriority;

public class PriorityScheduler {
    public boolean newRequestWins(BookingPriority newPriority, BookingPriority existingPriority) {
        return newPriority.getLevel() > existingPriority.getLevel();
    }

    public String priorityOrderForDisplay() {
        return "Examination > Faculty Lecture > Club Activity > Student Practice";
    }
}
