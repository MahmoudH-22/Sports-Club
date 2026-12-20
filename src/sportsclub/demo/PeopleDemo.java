package sportsclub.demo;

import sportsclub.model.person.*;

import sportsclub.exception.InsufficientBalanceException;
import sportsclub.model.Payable;
import sportsclub.model.activity.IndividualSport;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/** Console test for Member 1: every type, polymorphism, and every validation exception. */
public class PeopleDemo {

    public static void main(String[] args) {
        LocalDate adult = LocalDate.now().minusYears(30);
        LocalDate young = LocalDate.now().minusYears(20);

        System.out.println("=== 1. Create every type ===");
        Member std = new StandardMember("Omar Ali", "omar@mail.com", "01012345678", adult, 500);
        Member stu = new StudentMember("Salma Adel", "salma@mail.com", "01112345678", young, "2301555");
        Member pre = new PremiumMember("Karim Nabil", "karim@mail.com", "01212345678", adult, 1000);
        Coach coach = new Coach("Hany Samir", "hany@mail.com", "01512345678", adult, 150);
        HeadCoach head = new HeadCoach("Mona Fathy", "mona@mail.com", "01098765432", adult, 200, "Swimming", 1500);

        SportActivity swim = activity("Swimming", 200, head);
        swim.addTimeSlot(new TimeSlot(DayOfWeek.SUNDAY, LocalTime.of(10, 0), LocalTime.of(12, 0), "Pool"));
        SportActivity tennis = activity("Tennis", 150, coach);
        tennis.addTimeSlot(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(17, 0), LocalTime.of(18, 0), "Court 1"));
        tennis.addTimeSlot(new TimeSlot(DayOfWeek.WEDNESDAY, LocalTime.of(17, 0), LocalTime.of(18, 0), "Court 1"));
        SportActivity yoga = activity("Yoga", 100, coach);
        yoga.addTimeSlot(new TimeSlot(DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), "Studio"));

        std.addActivity(swim);
        std.addActivity(tennis);
        stu.addActivity(swim);
        stu.addActivity(tennis);
        coach.addActivity(tennis);
        head.addActivity(swim);

        System.out.println("\n=== 2. Polymorphism with Person[] ===");
        Person[] people = {std, stu, pre, coach, head};
        for (Person p : people) {
            System.out.println(p + "  age=" + p.getAge());
        }

        System.out.println("\n=== 3. Polymorphism with Payable[] ===");
        Payable[] payables = {std, stu, pre, coach, head};
        double sum = 0;
        for (Payable p : payables) {
            System.out.printf("%-35s -> %.2f%n", p.getPayableName(), p.getAmountDue());
            sum += p.getAmountDue();
        }
        System.out.printf("Total = %.2f%n", sum);

        System.out.println("\n=== 4. Static counter and coach schedule ===");
        System.out.println("Total members = " + Member.getTotalMembers());
        System.out.println("Coach weekly hours = " + coach.getWeeklyHours());
        System.out.println("Coach conflicts with Mon 17:30-18:30? "
                + coach.conflictsWith(new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(17, 30), LocalTime.of(18, 30), "Court 2")));
        System.out.println("Head coach salary (includes bonus) = " + head.calculateSalary());

        System.out.println("\n=== 5. Validation exceptions ===");
        try {
            new StandardMember("   ", "a@b.com", "01012345678", adult);
        } catch (IllegalArgumentException e) {
            System.out.println("Empty name      -> " + e.getMessage());
        }
        try {
            new StandardMember("Ali", "ali@", "01012345678", adult);
        } catch (IllegalArgumentException e) {
            System.out.println("Bad email       -> " + e.getMessage());
        }
        try {
            new StandardMember("Ali", "ali@mail.com", "123", adult);
        } catch (IllegalArgumentException e) {
            System.out.println("Bad phone       -> " + e.getMessage());
        }
        try {
            new StandardMember("Ali", "ali@mail.com", "01012345678", LocalDate.now().plusDays(1));
        } catch (IllegalArgumentException e) {
            System.out.println("Future birth    -> " + e.getMessage());
        }
        try {
            new StudentMember("Old Guy", "old@mail.com", "01012345678", adult, "2300001");
        } catch (IllegalArgumentException e) {
            System.out.println("Student too old -> " + e.getMessage());
        }
        try {
            new StudentMember("No Id", "noid@mail.com", "01012345678", young, " ");
        } catch (IllegalArgumentException e) {
            System.out.println("No university id-> " + e.getMessage());
        }
        try {
            std.deposit(-50);
        } catch (IllegalArgumentException e) {
            System.out.println("Negative deposit-> " + e.getMessage());
        }
        try {
            std.withdraw(10000);
        } catch (InsufficientBalanceException e) {
            System.out.println("Withdraw too much-> " + e.getMessage());
        }
        try {
            std.addActivity(yoga);   // standard members: max 2
        } catch (IllegalStateException e) {
            System.out.println("Activity limit  -> " + e.getMessage());
        }
        try {
            std.addActivity(swim);   // already enrolled
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Already enrolled-> " + e.getMessage());
        }
        try {
            new Coach("Bad Rate", "rate@mail.com", "01012345678", adult, -10);
        } catch (IllegalArgumentException e) {
            System.out.println("Negative rate   -> " + e.getMessage());
        }
        try {
            new HeadCoach("No Dept", "nd@mail.com", "01012345678", adult, 100, "", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Empty department-> " + e.getMessage());
        }
    }

    private static SportActivity activity(String name, double fee, Coach coach) {
        return new IndividualSport(name, 20, fee, coach, 0);
    }
}
