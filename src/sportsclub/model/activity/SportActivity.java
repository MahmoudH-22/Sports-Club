package sportsclub.model.activity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import sportsclub.model.Schedulable;
import sportsclub.model.person.Coach;
import sportsclub.model.person.Member;


public abstract class SportActivity implements Comparable<SportActivity>, Schedulable, Serializable {

    private static final long serialVersionUID = 1L;

    private static int nextId = 1;

    private final int id;
    private String name;
    private int capacity;
    private double baseFee;
    private Coach coach;
    private final ArrayList<TimeSlot> timeSlots = new ArrayList<>();
    private final ArrayList<Member> enrolled = new ArrayList<>();

  
    protected SportActivity(String name, int capacity, double baseFee, Coach coach) {
        this.name = validateName(name);
        this.capacity = validateCapacity(capacity);
        this.baseFee = validateFee(baseFee, "Base fee");
        this.coach = validateCoach(coach);
        this.id = generateId();  
    }

    private static synchronized int generateId() {
        return nextId++;
    }

    public static synchronized void setNextId(int next) {
        if (next < 1) {
            throw new IllegalArgumentException("Next id must be at least 1");
        }
        nextId = next;
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Activity name cannot be empty");
        }
        return name.trim();
    }

    private static int validateCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be more than 0");
        }
        return capacity;
    }

    protected static double validateFee(double fee, String what) {
        if (fee < 0 || Double.isNaN(fee) || Double.isInfinite(fee)) {
            throw new IllegalArgumentException(what + " cannot be negative");
        }
        return fee;
    }

    private static Coach validateCoach(Coach coach) {
        if (coach == null) {
            throw new IllegalArgumentException("An activity needs a coach");
        }
        return coach;
    }


    public abstract double calculateMonthlyCost();

    /** @return "Team", "Individual" or "Fitness" */
    public abstract String getCategory();

   
    public final double getFeeFor(Member m) {
        if (m == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }
        return calculateMonthlyCost() * (1 - m.getDiscountRate());
    }

    // ---------- getters and setters ----------
    public int getId() { return id; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public double getBaseFee() { return baseFee; }
    public Coach getCoach() { return coach; }

    public void setName(String name) { this.name = validateName(name); }
    public void setBaseFee(double baseFee) { this.baseFee = validateFee(baseFee, "Base fee"); }

    public void setCapacity(int capacity) {
        validateCapacity(capacity);
        if (capacity < enrolled.size()) {
            throw new IllegalArgumentException("Capacity cannot be less than the "
                    + enrolled.size() + " members already enrolled");
        }
        this.capacity = capacity;
    }

    // ---------- enrollment ----------

    public List<Member> getEnrolled() {
        return Collections.unmodifiableList(enrolled);
    }

    public boolean isFull() {
        return enrolled.size() >= capacity;
    }

    public int getAvailablePlaces() {
        return capacity - enrolled.size();
    }

   
    public void addMember(Member m) {
        if (m == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }
        if (isFull()) {
            throw new IllegalStateException(name + " is full");
        }
        if (!enrolled.contains(m)) {
            enrolled.add(m);
        }
    }

    public void removeMember(Member m) {
        enrolled.remove(m);
    }

    // ---------- schedule (Schedulable) ----------

    @Override
    public List<TimeSlot> getTimeSlots() {
        return Collections.unmodifiableList(timeSlots);
    }

    /** Only {@code Club.addTimeSlot} calls this, after it has checked for conflicts. */
    public void addTimeSlot(TimeSlot slot) {
        if (slot == null) {
            throw new IllegalArgumentException("Time slot cannot be null");
        }
        if (!timeSlots.contains(slot)) {
            timeSlots.add(slot);
        }
    }

    public void removeTimeSlot(TimeSlot slot) {
        timeSlots.remove(slot);
    }

    // ---------- Comparable: natural order ----------

   
    @Override
    public int compareTo(SportActivity o) {
        int byCost = Double.compare(calculateMonthlyCost(), o.calculateMonthlyCost());
        return byCost != 0 ? byCost : name.compareToIgnoreCase(o.name);
    }

    // ---------- Object methods ----------
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SportActivity)) return false;
        return id == ((SportActivity) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format("#%d %s [%s] %.2f EGP/month, %d/%d places, coach %s",
                id, name, getCategory(), calculateMonthlyCost(), enrolled.size(), capacity, coach.getName());
    }
}
