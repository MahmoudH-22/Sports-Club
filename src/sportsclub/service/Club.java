package sportsclub.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import sportsclub.exception.EnrollmentException;
import sportsclub.exception.NotFoundException;
import sportsclub.exception.PaymentException;
import sportsclub.exception.ScheduleConflictException;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TimeSlot;
import sportsclub.model.payment.Payment;
import sportsclub.model.payment.Receipt;
import sportsclub.model.person.Coach;
import sportsclub.model.person.Member;

/**
 * Holds all of the club's data and enforces the business rules.
 * <p>
 * Aggregation: a {@code Club} HAS members, coaches, activities and payments
 * (the same idea as Lab 6's {@code Canvas}). Methods are {@code synchronized}
 * because the auto-save thread reads the same lists (Lab 11).
 * <p>
 * The rules throw exceptions here; the screens catch them and show an alert
 * (DESIGN.md section 5.2).
 * <p>
 * DAY-1 STUB: every method name is final (shared contract, DESIGN.md section 1A),
 * but most bodies are still TODO and return dummy values.
 */
public class Club implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Coach> coaches = new ArrayList<>();
    private final ArrayList<SportActivity> activities = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();

    // ------------------------------------------------------------------
    // Getters (read-only lists, so nobody can bypass the rules below)
    // ------------------------------------------------------------------

    /** @return all members, read-only */
    public synchronized List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    /** @return all coaches, read-only */
    public synchronized List<Coach> getCoaches() {
        return Collections.unmodifiableList(coaches);
    }

    /** @return all activities, read-only */
    public synchronized List<SportActivity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    /** @return the payment history, read-only */
    public synchronized List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    // ------------------------------------------------------------------
    // Members
    // ------------------------------------------------------------------

    /**
     * Adds a member to the club.
     *
     * @param member the new member (not null)
     */
    public synchronized void addMember(Member member) {
        // TODO Member 5
    }

    /**
     * Removes a member from the club and from all of their activities.
     *
     * @param member the member to remove
     */
    public synchronized void removeMember(Member member) {
        // TODO Member 5
    }

    /**
     * Finds a member by ID.
     *
     * @param id the member's ID
     * @return the member
     * @throws NotFoundException if no member has this ID
     */
    public synchronized Member findMemberById(int id) throws NotFoundException {
        // TODO Member 5
        throw new NotFoundException("Not written yet: findMemberById(" + id + ")");
    }

    // ------------------------------------------------------------------
    // Coaches
    // ------------------------------------------------------------------

    /**
     * Adds a coach to the club.
     *
     * @param coach the new coach (not null)
     */
    public synchronized void addCoach(Coach coach) {
        // TODO Member 5
    }

    /**
     * Removes a coach from the club.
     *
     * @param coach the coach to remove
     */
    public synchronized void removeCoach(Coach coach) {
        // TODO Member 5
    }

    /**
     * Finds a coach by ID.
     *
     * @param id the coach's ID
     * @return the coach
     * @throws NotFoundException if no coach has this ID
     */
    public synchronized Coach findCoachById(int id) throws NotFoundException {
        // TODO Member 5
        throw new NotFoundException("Not written yet: findCoachById(" + id + ")");
    }

    // ------------------------------------------------------------------
    // Activities and enrollment
    // ------------------------------------------------------------------

    /**
     * Adds an activity to the club.
     *
     * @param activity the new activity (not null)
     */
    public synchronized void addActivity(SportActivity activity) {
        // TODO Member 5
    }

    /**
     * Removes an activity and unenrolls all of its members.
     *
     * @param activity the activity to remove
     */
    public synchronized void removeActivity(SportActivity activity) {
        // TODO Member 5
    }

    /**
     * Finds an activity by ID.
     *
     * @param id the activity's ID
     * @return the activity
     * @throws NotFoundException if no activity has this ID
     */
    public synchronized SportActivity findActivityById(int id) throws NotFoundException {
        // TODO Member 5
        throw new NotFoundException("Not written yet: findActivityById(" + id + ")");
    }

    /**
     * Enrolls a member in an activity. Checks everything first and only then
     * changes anything (DESIGN.md section 5.3).
     *
     * @param member   the member
     * @param activity the activity
     * @throws EnrollmentException {@code AlreadyEnrolledException},
     *         {@code ActivityFullException} or {@code ActivityLimitReachedException}
     */
    public synchronized void enroll(Member member, SportActivity activity) throws EnrollmentException {
        // TODO Member 5
    }

    /**
     * Removes a member from an activity.
     *
     * @param member   the member
     * @param activity the activity
     */
    public synchronized void unenroll(Member member, SportActivity activity) {
        // TODO Member 5
    }

    /**
     * Returns the activities as a sorted copy. The stored list is not changed.
     * Uses {@code GenericSort.sort} (DESIGN.md section 4.4).
     *
     * @param order the sort order, or {@code null} for the natural order (price)
     * @return a new, sorted array
     */
    public synchronized SportActivity[] getActivitiesSorted(Comparator<? super SportActivity> order) {
        // TODO Member 5: copy to an array, then call GenericSort.sort
        return activities.toArray(new SportActivity[0]);
    }

    // ------------------------------------------------------------------
    // Schedule (Member 3 writes these bodies)
    // ------------------------------------------------------------------

    /**
     * Adds a time slot to an activity.
     *
     * @param activity the activity
     * @param slot     the new time slot
     * @throws ScheduleConflictException if the slot clashes with another activity
     *         in the same place, or the coach is already busy at that time
     */
    public synchronized void addTimeSlot(SportActivity activity, TimeSlot slot) throws ScheduleConflictException {
        // TODO Member 3
    }

    /**
     * Removes a time slot from an activity.
     *
     * @param activity the activity
     * @param slot     the time slot to remove
     */
    public synchronized void removeTimeSlot(SportActivity activity, TimeSlot slot) {
        // TODO Member 3
    }

    // ------------------------------------------------------------------
    // Payments
    // ------------------------------------------------------------------

    /**
     * Processes a payment and adds it to the history if it succeeds.
     *
     * @param payment the payment to process
     * @return the receipt
     * @throws PaymentException {@code InsufficientBalanceException} or
     *         {@code PaymentDeclinedException}
     */
    public synchronized Receipt pay(Payment payment) throws PaymentException {
        // TODO Member 5: call payment.process(), then add it to payments
        return null;
    }

    // ------------------------------------------------------------------
    // Totals for the dashboard
    // ------------------------------------------------------------------

    /**
     * Total money the members owe each month. One loop over {@code Payable[]}.
     *
     * @return expected monthly income
     */
    public synchronized double getTotalExpectedIncome() {
        // TODO Member 5
        return 0;
    }

    /**
     * Total monthly salaries of all coaches. One loop over {@code Payable[]}.
     *
     * @return total salaries
     */
    public synchronized double getTotalSalaries() {
        // TODO Member 5
        return 0;
    }

    /**
     * Expected income minus salaries.
     *
     * @return net monthly income
     */
    public synchronized double getNetIncome() {
        return getTotalExpectedIncome() - getTotalSalaries();
    }
}
