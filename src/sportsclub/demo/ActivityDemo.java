package sportsclub.demo;

import java.time.LocalDate;
import sportsclub.exception.EnrollmentException;
import sportsclub.model.activity.FitnessClass;
import sportsclub.model.activity.IndividualSport;
import sportsclub.model.activity.Intensity;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TeamSport;
import sportsclub.model.person.Coach;
import sportsclub.model.person.Member;
import sportsclub.model.person.PremiumMember;
import sportsclub.model.person.StandardMember;
import sportsclub.model.person.StudentMember;
import sportsclub.service.Club;
import sportsclub.util.ActivityComparators;
import sportsclub.util.GenericSort;

/** Console test for Member 2: every activity type, polymorphic cost, the generic sort and enrollment. */
public class ActivityDemo {

    public static void main(String[] args) {
        Coach ahmed = new Coach("Ahmed Hassan", "ahmed@club.com", "01012345678", 150);
        Coach sara = new Coach("Sara Ali", "sara@club.com", "01098765432", 150);

        SportActivity football = new TeamSport("Football", 22, 200, ahmed, 11, 1100);
        SportActivity tennis = new IndividualSport("Tennis", 2, 250, sara, 80);
        SportActivity yoga = new FitnessClass("Yoga", 15, 180, sara, Intensity.LOW);
        SportActivity zumba = new FitnessClass("Zumba", 15, 180, ahmed, Intensity.HIGH);
        SportActivity swimming = new IndividualSport("Swimming", 10, 150, sara, 50);

        Club club = new Club();
        for (SportActivity a : new SportActivity[] {football, tennis, yoga, zumba, swimming}) {
            club.addActivity(a);
        }

        System.out.println("=== 1. Polymorphism: each type has its own cost formula ===");
        for (SportActivity a : club.getActivities()) {
            System.out.printf("%-10s %-10s -> %7.2f EGP/month%n", a.getName(), a.getCategory(), a.calculateMonthlyCost());
        }

        System.out.println("\n=== 2. Final template method getFeeFor: same activity, three member types ===");
        LocalDate adult = LocalDate.now().minusYears(30);
        Member std = new StandardMember("Omar Ali", "omar@mail.com", "01012345678", adult);
        Member stu = new StudentMember("Salma Adel", "salma@mail.com", "01112345678", LocalDate.now().minusYears(20), "2301555");
        Member pre = new PremiumMember("Karim Nabil", "karim@mail.com", "01212345678", adult);
        for (Member m : new Member[] {std, stu, pre}) {
            System.out.printf("%-16s pays %7.2f for Tennis (discount %.0f%%)%n",
                    m.getRole(), tennis.getFeeFor(m), m.getDiscountRate() * 100);
        }

        System.out.println("\n=== 3. Enrollment rules and their exceptions ===");
        club.addMember(std);
        club.addMember(stu);
        club.addMember(pre);
        tryEnroll(club, std, tennis);
        tryEnroll(club, stu, tennis);
        tryEnroll(club, pre, tennis);      // Tennis has 2 places -> ActivityFullException
        tryEnroll(club, std, tennis);      // AlreadyEnrolledException
        tryEnroll(club, std, yoga);
        tryEnroll(club, std, zumba);       // Standard limit -> ActivityLimitReachedException

        System.out.println("\n=== 4. Generic sort, every option ===");
        print("Price (natural order, Comparable)", club.getActivitiesSorted(null));
        print("Name", club.getActivitiesSorted(ActivityComparators.BY_NAME));
        print("Available places", club.getActivitiesSorted(ActivityComparators.BY_AVAILABLE_PLACES));
        print("Category, then price", club.getActivitiesSorted(ActivityComparators.BY_CATEGORY));
        print("Coach", club.getActivitiesSorted(ActivityComparators.BY_COACH_NAME));

        System.out.println("\n=== 5. GenericSort works for any Comparable type, not only activities ===");
        String[] words = {"pear", "apple", "fig"};
        Integer[] numbers = {5, 3, 9, 1};
        GenericSort.sort(words);
        GenericSort.sort(numbers);
        System.out.println(String.join(", ", words) + "   " + java.util.Arrays.toString(numbers));

        System.out.println("\n=== 6. Validation exceptions ===");
        tryCreate("Empty name", () -> new TeamSport(" ", 10, 100, ahmed, 5, 0));
        tryCreate("Capacity 0", () -> new IndividualSport("Golf", 0, 100, ahmed, 0));
        tryCreate("Negative fee", () -> new FitnessClass("Pilates", 10, -5, sara, Intensity.LOW));
        tryCreate("Team of 1", () -> new TeamSport("Volleyball", 12, 100, ahmed, 1, 0));
        tryCreate("No coach", () -> new FitnessClass("Spinning", 10, 100, null, Intensity.HIGH));
    }

    private static void tryEnroll(Club club, Member m, SportActivity a) {
        try {
            club.enroll(m, a);
            System.out.println("   enrolled " + m.getName() + " in " + a.getName());
        } catch (EnrollmentException e) {
            System.out.println("   " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void print(String title, SportActivity[] sorted) {
        System.out.print(String.format("%-34s", title + ":"));
        for (SportActivity a : sorted) {
            System.out.print(" " + a.getName());
        }
        System.out.println();
    }

    private static void tryCreate(String what, Runnable r) {
        try {
            r.run();
            System.out.println("   " + what + ": NOT rejected (bug)");
        } catch (IllegalArgumentException e) {
            System.out.printf("   %-13s -> %s%n", what, e.getMessage());
        }
    }
}
