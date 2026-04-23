package com.campus.dao;

import com.campus.model.TimeSlot;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TimeSlotDAO {
    public List<TimeSlot> findAll() {
        List<TimeSlot> slots = new ArrayList<>();
        slots.add(buildSlot(1, "09:00-11:00", LocalTime.of(9, 0), LocalTime.of(11, 0)));
        slots.add(buildSlot(2, "10:00-12:00", LocalTime.of(10, 0), LocalTime.of(12, 0)));
        slots.add(buildSlot(3, "11:30-13:30", LocalTime.of(11, 30), LocalTime.of(13, 30)));
        slots.add(buildSlot(4, "12:00-14:00", LocalTime.of(12, 0), LocalTime.of(14, 0)));
        slots.add(buildSlot(5, "13:00-15:00", LocalTime.of(13, 0), LocalTime.of(15, 0)));
        slots.add(buildSlot(6, "14:00-16:00", LocalTime.of(14, 0), LocalTime.of(16, 0)));
        slots.add(buildSlot(7, "15:00-17:00", LocalTime.of(15, 0), LocalTime.of(17, 0)));
        return slots;
    }

    public String findLabelById(int slotId) {
        for (TimeSlot slot : findAll()) {
            if (slot.getSlotId() == slotId) {
                return slot.getSlotName();
            }
        }
        return "10:00-12:00";
    }

    private TimeSlot buildSlot(int id, String label, LocalTime start, LocalTime end) {
        TimeSlot slot = new TimeSlot();
        slot.setSlotId(id);
        slot.setSlotName(label);
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setDisplayOrder(id);
        return slot;
    }
}
