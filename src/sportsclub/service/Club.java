package sportsclub.service;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import sportsclub.exception.ActivityFullException;
import sportsclub.exception.ActivityLimitReachedException;
import sportsclub.exception.AlreadyEnrolledException;
import sportsclub.exception.EnrollmentException;
import sportsclub.exception.NotFoundException;
import sportsclub.exception.PaymentException;
import sportsclub.exception.ScheduleConflictException;
import sportsclub.model.Payable;
import sportsclub.model.activity.ScheduledSession;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TimeSlot;
import sportsclub.model.payment.Payment;
import sportsclub.model.payment.PaymentStatus;
import sportsclub.model.payment.Receipt;
import sportsclub.model.person.Coach;
import sportsclub.model.person.Member;
import sportsclub.model.person.Person;
import sportsclub.util.GenericSort;

public class Club implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Coach> coaches = new ArrayList<>();
    private final ArrayList<SportActivity> activities = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();

    public synchronized List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public synchronized List<Coach> getCoaches() {
        return Collections.unmodifiableList(coaches);
    }

    public synchronized List<SportActivity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    public synchronized List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public synchronized void addMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }
        if (!members.contains(member)) {
            members.add(member);
        }
    }

    public synchronized void removeMember(Member member) {
        if (!members.remove(member)) {
            return;
        }
        for (SportActivity activity : new ArrayList<>(member.getActivities())) {
            activity.removeMember(member);
            member.removeActivity(activity);
        }
        Member.memberRemoved();
    }

    public synchronized Member findMemberById(int id) throws NotFoundException {
        for (Member member : members) {
            if (member.getId() == id) {
                return member;
            }
        }
        throw new NotFoundException("No member with ID " + id);
    }

    public synchronized void addCoach(Coach coach) {
        if (coach == null) {
            throw new IllegalArgumentException("Coach cannot be null");
        }
        if (!coaches.contains(coach)) {
            coaches.add(coach);
        }
    }

    public synchronized void removeCoach(Coach coach) {
        if (coach == null || !coaches.contains(coach)) {
            return;
        }
        if (!coach.getActivities().isEmpty()) {
            throw new IllegalStateException(coach.getName() + " still coaches "
                    + coach.getActivities().size() + " activities. Remove those activities first.");
        }
        coaches.remove(coach);
    }

    public synchronized Coach findCoachById(int id) throws NotFoundException {
        for (Coach coach : coaches) {
            if (coach.getId() == id) {
                return coach;
            }
        }
        throw new NotFoundException("No coach with ID " + id);
    }

    public synchronized void addActivity(SportActivity activity) {
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null");
        }
        if (activities.contains(activity)) {
            return;
        }
        Coach coach = activity.getCoach();
        if (!coaches.contains(coach)) {
            coaches.add(coach);
        }
        if (!coach.getActivities().contains(activity)) {
            coach.addActivity(activity);
        }
        activities.add(activity);
    }

    public synchronized void removeActivity(SportActivity activity) {
        if (!activities.remove(activity)) {
            return;
        }
        for (Member member : new ArrayList<>(activity.getEnrolled())) {
            activity.removeMember(member);
            member.removeActivity(activity);
        }
        if (activity.getCoach().getActivities().contains(activity)) {
            activity.getCoach().removeActivity(activity);
        }
    }

    public synchronized SportActivity findActivityById(int id) throws NotFoundException {
        for (SportActivity activity : activities) {
            if (activity.getId() == id) {
                return activity;
            }
        }
        throw new NotFoundException("No activity with ID " + id);
    }

    public synchronized void enroll(Member member, SportActivity activity) throws EnrollmentException {
        if (member == null || activity == null) {
            throw new IllegalArgumentException("Choose a member and an activity");
        }
        if (!members.contains(member) || !activities.contains(activity)) {
            throw new IllegalStateException("The member and the activity must both belong to this club");
        }
        if (activity.getEnrolled().contains(member)) {
            throw new AlreadyEnrolledException(member.getName() + " is already enrolled in " + activity.getName());
        }
        if (activity.isFull()) {
            throw new ActivityFullException(activity.getName() + " is full (" + activity.getCapacity() + " places)");
        }
        if (member.getActivities().size() >= member.getMaxActivities()) {
            throw new ActivityLimitReachedException(member.getName() + " is a " + member.getRole()
                    + " and can join at most " + member.getMaxActivities() + " activities");
        }
        activity.addMember(member);
        member.addActivity(activity);
    }

    public synchronized void unenroll(Member member, SportActivity activity) {
        if (member == null || activity == null || !activity.getEnrolled().contains(member)) {
            return;
        }
        activity.removeMember(member);
        member.removeActivity(activity);
    }

    public synchronized SportActivity[] getActivitiesSorted(Comparator<? super SportActivity> order) {
        SportActivity[] copy = activities.toArray(new SportActivity[0]);
        if (order == null) {
            GenericSort.sort(copy);
        } else {
            GenericSort.sort(copy, order);
        }
        return copy;
    }

    public synchronized void addTimeSlot(SportActivity activity, TimeSlot slot) throws ScheduleConflictException {
        if (activity == null || slot == null) {
            throw new IllegalArgumentException("Activity and time slot are required");
        }
        if (!activities.contains(activity)) {
            throw new IllegalStateException(activity.getName() + " is not an activity of this club");
        }
        for (SportActivity other : activities) {
            for (TimeSlot existing : other.getTimeSlots()) {
                if (existing.overlaps(slot)) {
                    throw new ScheduleConflictException(slot.getLocation() + " is already used by "
                            + other.getName() + " at " + existing.getTimeText());
                }
            }
        }
        Coach coach = activity.getCoach();
        if (coach.conflictsWith(slot)) {
            throw new ScheduleConflictException("Coach " + coach.getName()
                    + " is already busy at " + slot.getTimeText());
        }
        activity.addTimeSlot(slot);
    }

    public synchronized void removeTimeSlot(SportActivity activity, TimeSlot slot) {
        if (activity == null || slot == null) {
            throw new IllegalArgumentException("Activity and time slot are required");
        }
        activity.removeTimeSlot(slot);
    }

    public synchronized Map<DayOfWeek, List<ScheduledSession>> getWeeklySchedule() {
        Map<DayOfWeek, List<ScheduledSession>> week = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            week.put(day, new ArrayList<>());
        }
        for (SportActivity activity : activities) {
            for (TimeSlot slot : activity.getTimeSlots()) {
                week.get(slot.getDay()).add(new ScheduledSession(activity, slot));
            }
        }
        for (List<ScheduledSession> day : week.values()) {
            day.sort(Comparator.comparing((ScheduledSession s) -> s.getSlot().getStart()));
        }
        return week;
    }

    public Receipt pay(Payment payment) throws PaymentException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        Receipt receipt = payment.process();
        synchronized (this) {
            payments.add(payment);
        }
        return receipt;
    }

    public synchronized double getTotalExpectedIncome() {
        return sumAmountDue(members.toArray(new Payable[0]));
    }

    public synchronized double getTotalSalaries() {
        return sumAmountDue(coaches.toArray(new Payable[0]));
    }

    public synchronized double getNetIncome() {
        return getTotalExpectedIncome() - getTotalSalaries();
    }

    public synchronized double getTotalCollected() {
        double total = 0;
        for (Payment payment : payments) {
            if (payment.getStatus() == PaymentStatus.PAID) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    public synchronized void restoreCounters() {
        int maxPerson = 0;
        for (Member member : members) {
            maxPerson = Math.max(maxPerson, member.getId());
        }
        for (Coach coach : coaches) {
            maxPerson = Math.max(maxPerson, coach.getId());
        }
        int maxActivity = 0;
        int maxPayment = 0;
        for (SportActivity activity : activities) {
            maxActivity = Math.max(maxActivity, activity.getId());
            maxPerson = Math.max(maxPerson, activity.getCoach().getId());
        }
        for (Payment payment : payments) {
            maxPayment = Math.max(maxPayment, payment.getId());
            maxPerson = Math.max(maxPerson, payment.getMember().getId());
        }
        Person.setNextId(maxPerson + 1);
        SportActivity.setNextId(maxActivity + 1);
        Payment.setNextId(maxPayment + 1);
        Member.setTotalMembers(members.size());
    }

    private static double sumAmountDue(Payable[] items) {
        double total = 0;
        for (Payable item : items) {
            total += item.getAmountDue();
        }
        return total;
    }
}
