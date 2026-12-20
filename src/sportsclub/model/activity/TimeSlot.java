package sportsclub.model.activity;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Objects;

/**
 * One time slot of the weekly schedule: a day, a start, an end and a place.
 * Immutable: final class, private final fields, no setters. Safe to share
 * between a coach, an activity and the screen (and between threads).
 * Serializable because SportActivity stores slots and the club is saved to a file.
 */
public final class TimeSlot implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final LocalTime OPENING = LocalTime.of(7, 0);
    private static final LocalTime CLOSING = LocalTime.of(23, 0);

    private final DayOfWeek day;
    private final LocalTime start;
    private final LocalTime end;
    private final String location;

    /**
     * @throws IllegalArgumentException if a value is missing, the end is not after
     *         the start, the time is outside club hours, or the location is empty
     */
    public TimeSlot(DayOfWeek day, LocalTime start, LocalTime end, String location) {
        if (day == null || start == null || end == null) {
            throw new IllegalArgumentException("Day, start and end are required");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        if (start.isBefore(OPENING) || end.isAfter(CLOSING)) {
            throw new IllegalArgumentException("Time must be between " + OPENING + " and " + CLOSING);
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
        this.day = day;
        this.start = start;
        this.end = end;
        this.location = location.trim();
    }

    public DayOfWeek getDay() { return day; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public String getLocation() { return location; }

    public Duration getDuration() {
        return Duration.between(start, end);
    }

    /** @return the length in hours, for example 1.5 (used by Coach for salary) */
    public double getDurationHours() {
        return getDuration().toMinutes() / 60.0;
    }

    /** Same day and the times cross, in any location (used for the coach check). */
    public boolean overlapsInTime(TimeSlot other) {
        return day == other.day
                && start.isBefore(other.end)
                && other.start.isBefore(end);
    }

    /** Same day, the times cross, and the same location (used for the room check). */
    public boolean overlaps(TimeSlot other) {
        return overlapsInTime(other) && location.equalsIgnoreCase(other.location);
    }

    /** @return a NEW slot moved by the given duration; this slot does not change */
    public TimeSlot shiftedBy(Duration d) {
        return new TimeSlot(day, start.plus(d), end.plus(d), location);
    }

    /** @return a NEW slot in another place; this slot does not change */
    public TimeSlot withLocation(String newLocation) {
        return new TimeSlot(day, start, end, newLocation);
    }

    /** Example: "MON 18:00–19:30" */
    public String getTimeText() {
        String d = day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase();
        return d + " " + start + "–" + end;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot)) return false;
        TimeSlot t = (TimeSlot) o;
        return day == t.day
                && start.equals(t.start)
                && end.equals(t.end)
                && location.equalsIgnoreCase(t.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(day, start, end, location.toLowerCase());
    }

    /** Example: "MON 18:00–19:30 @ Court 1" */
    @Override
    public String toString() {
        return getTimeText() + " @ " + location;
    }
}
