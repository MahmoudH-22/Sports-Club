package sportsclub.demo;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import sportsclub.exception.ScheduleConflictException;
import sportsclub.model.activity.FitnessClass;
import sportsclub.model.activity.IndividualSport;
import sportsclub.model.activity.Intensity;
import sportsclub.model.activity.ScheduledSession;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TeamSport;
import sportsclub.model.activity.TimeSlot;
import sportsclub.model.person.Coach;
import sportsclub.service.Club;

/**
 * Console test for the schedule rules. Needs Club.addActivity to be written (Member 5)
 * and the Member 3 part of Club (addTimeSlot, removeTimeSlot, getWeeklySchedule).
 */
public class ScheduleDemo {

    public static void main(String[] args) throws Exception {
        Club club = sampleClub();
        SportActivity football = club.getActivities().get(0);
        SportActivity basketball = club.getActivities().get(1);
        SportActivity swimming = club.getActivities().get(2);

        System.out.println("1) Normal add");
        TimeSlot footballSlot = new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(19, 30), "Court 1");
        club.addTimeSlot(football, footballSlot);
        System.out.println("   added " + footballSlot);

        System.out.println("2) Room conflict (Court 1 is already used)");
        tryAdd(club, basketball, new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(19, 0), LocalTime.of(20, 0), "Court 1"));

        System.out.println("3) Coach conflict (same coach, different room)");
        tryAdd(club, basketball, new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(19, 0), LocalTime.of(20, 0), "Court 2"));

        System.out.println("4) Touching slots are fine (19:30 starts when 19:30 ends)");
        tryAdd(club, basketball, new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(19, 30), LocalTime.of(20, 30), "Court 1"));

        System.out.println("5) Nothing changed after the failed attempts");
        System.out.println("   Football slots:   " + football.getTimeSlots());
        System.out.println("   Basketball slots: " + basketball.getTimeSlots());

        System.out.println("6) Invalid slot (end before start)");
        try {
            new TimeSlot(DayOfWeek.TUESDAY, LocalTime.of(20, 0), LocalTime.of(18, 0), "Pool");
        } catch (IllegalArgumentException e) {
            System.out.println("   rejected: " + e.getMessage());
        }

        System.out.println("7) shiftedBy leaves the original unchanged");
        TimeSlot shifted = footballSlot.shiftedBy(Duration.ofHours(1));
        System.out.println("   original: " + footballSlot);
        System.out.println("   shifted : " + shifted);

        System.out.println("8) Other coach, same time, different place is fine");
        tryAdd(club, swimming, new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(19, 0), "Pool"));

        System.out.println("9) Remove a slot");
        club.removeTimeSlot(swimming, swimming.getTimeSlots().get(0));
        System.out.println("   Swimming slots: " + swimming.getTimeSlots());

        System.out.println("10) Weekly schedule");
        for (Map.Entry<DayOfWeek, List<ScheduledSession>> e : club.getWeeklySchedule().entrySet()) {
            for (ScheduledSession s : e.getValue()) {
                System.out.println("   " + s.getActivity().getName() + " -> " + s.getSlot());
            }
        }
    }

    private static void tryAdd(Club club, SportActivity a, TimeSlot slot) {
        try {
            club.addTimeSlot(a, slot);
            System.out.println("   added " + a.getName() + ": " + slot);
        } catch (ScheduleConflictException e) {
            System.out.println("   CONFLICT: " + e.getMessage());
        }
    }

    /** A club with four activities and two coaches, used by the demos. */
    public static Club sampleClub() {
        // If Person rejects these email/phone formats, change them to valid ones.
        Coach ahmed = new Coach("Ahmed Hassan", "ahmed@club.com", "01012345678", 150);
        Coach sara = new Coach("Sara Ali", "sara@club.com", "01098765432", 150);

        Club club = new Club();
        club.addActivity(new TeamSport("Football", 20, 100, ahmed, 11, 1100));
        club.addActivity(new TeamSport("Basketball", 20, 100, ahmed, 5, 500));
        club.addActivity(new IndividualSport("Swimming", 20, 100, sara, 50));
        club.addActivity(new FitnessClass("Yoga", 20, 100, sara, Intensity.LOW));
        return club;
    }
}
