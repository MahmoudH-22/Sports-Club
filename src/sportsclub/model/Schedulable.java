package sportsclub.model;

import java.util.List;

import sportsclub.model.activity.TimeSlot;

public interface Schedulable {

    // All the time slots this object (coach or activity) is booked in
    List<TimeSlot> getTimeSlots();

    // True if the given slot clashes with any of this object's slots, in time
    default boolean conflictsWith(TimeSlot slot) {
        for (TimeSlot s : getTimeSlots()) {
            if (s.overlapsInTime(slot)) {
                return true;
            }
        }
        return false;
    }
}
