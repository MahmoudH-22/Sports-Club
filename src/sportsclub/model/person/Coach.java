package sportsclub.model.person;

import sportsclub.model.Payable;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.Schedulable;
import sportsclub.model.activity.TimeSlot;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Coach extends Person implements Payable, Schedulable {
    private static final long serialVersionUID = 1L;
    private static final int WEEKS_PER_MONTH = 4;

    private double hourlyRate;
    private final List<SportActivity> activities = new ArrayList<>();

    public Coach(String name, String email, String phone, LocalDate birthDate, double hourlyRate) {
        super(name, email, phone, birthDate);
        this.hourlyRate = validateRate(hourlyRate);
    }

    public Coach(String name, String email, String phone, double hourlyRate) {
        super(name, email, phone);
        this.hourlyRate = validateRate(hourlyRate);
    }

    private static double validateRate(double rate) {
        if (!(rate > 0) || Double.isInfinite(rate)) {
            throw new IllegalArgumentException("Hourly rate must be positive");
        }
        return rate;
    }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = validateRate(hourlyRate); }

    public List<SportActivity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    public void addActivity(SportActivity activity) {
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null");
        }
        if (activities.contains(activity)) {
            throw new IllegalArgumentException("Already coaching " + activity.getName());
        }
        activities.add(activity);
    }

    public void removeActivity(SportActivity activity) {
        if (!activities.remove(activity)) {
            throw new IllegalArgumentException("Not coaching that activity");
        }
    }

    public double getWeeklyHours() {
        double hours = 0;
        for (SportActivity activity : activities) {
            for (TimeSlot slot : activity.getTimeSlots()) {
                hours += slot.getDurationHours();
            }
        }
        return hours;
    }

    public double calculateSalary() {
        return getWeeklyHours() * WEEKS_PER_MONTH * hourlyRate;
    }

    @Override
    public double getAmountDue() {
        return calculateSalary();
    }

    @Override
    public String getPayableName() {
        return getName();
    }

    @Override
    public List<TimeSlot> getTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        for (SportActivity activity : activities) {
            slots.addAll(activity.getTimeSlots());
        }
        return Collections.unmodifiableList(slots);
    }

   
    @Override
    public boolean conflictsWith(TimeSlot slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Time slot cannot be null");
        }
        for (TimeSlot existing : getTimeSlots()) {
            if (existing.overlapsInTime(slot)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getRole() { return "Coach"; }

    @Override
    public String toString() {
        return super.toString() + " rate=" + hourlyRate + "/h";
    }
}
