package sportsclub.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import sportsclub.exception.ClubException;
import sportsclub.model.activity.FitnessClass;
import sportsclub.model.activity.IndividualSport;
import sportsclub.model.activity.Intensity;
import sportsclub.model.activity.SportActivity;
import sportsclub.model.activity.TeamSport;
import sportsclub.model.activity.TimeSlot;
import sportsclub.model.payment.CashPayment;
import sportsclub.model.payment.WalletPayment;
import sportsclub.model.person.Coach;
import sportsclub.model.person.HeadCoach;
import sportsclub.model.person.Member;
import sportsclub.model.person.PremiumMember;
import sportsclub.model.person.StandardMember;
import sportsclub.model.person.StudentMember;

public final class SampleData {

    private SampleData() {
    }

    public static Club create() {
        Club club = new Club();
        try {
            fill(club);
        } catch (ClubException e) {
            throw new IllegalStateException("Sample data is not valid: " + e.getMessage(), e);
        }
        return club;
    }

    private static void fill(Club club) throws ClubException {
        Coach ahmed = new HeadCoach("Ahmed Samir", "ahmed.samir@club.com", "01001112233",
                yearsAgo(45), 80, "Team Sports", 1500);
        Coach mona = new Coach("Mona Adel", "mona.adel@club.com", "01112223344", yearsAgo(32), 70);
        Coach karim = new Coach("Karim Fathy", "karim.fathy@club.com", "01223334455", yearsAgo(29), 60);
        club.addCoach(ahmed);
        club.addCoach(mona);
        club.addCoach(karim);

        SportActivity football = new TeamSport("Football", 22, 250, ahmed, 11, 100);
        SportActivity basketball = new TeamSport("Basketball", 12, 220, ahmed, 5, 80);
        SportActivity tennis = new IndividualSport("Tennis", 4, 300, mona, 75);
        SportActivity swimming = new IndividualSport("Swimming", 15, 280, mona, 50);
        SportActivity yoga = new FitnessClass("Yoga", 20, 180, karim, Intensity.LOW);
        SportActivity crossfit = new FitnessClass("CrossFit", 10, 260, karim, Intensity.HIGH);
        for (SportActivity activity : new SportActivity[] {football, basketball, tennis, swimming, yoga, crossfit}) {
            club.addActivity(activity);
        }

        slot(club, football, DayOfWeek.MONDAY, 18, 0, 20, 0, "Main Field");
        slot(club, football, DayOfWeek.THURSDAY, 18, 0, 20, 0, "Main Field");
        slot(club, basketball, DayOfWeek.TUESDAY, 17, 0, 19, 0, "Indoor Court");
        slot(club, basketball, DayOfWeek.SATURDAY, 10, 0, 12, 0, "Indoor Court");
        slot(club, tennis, DayOfWeek.MONDAY, 16, 0, 17, 30, "Tennis Court");
        slot(club, tennis, DayOfWeek.WEDNESDAY, 16, 0, 17, 30, "Tennis Court");
        slot(club, swimming, DayOfWeek.TUESDAY, 9, 0, 10, 30, "Pool");
        slot(club, swimming, DayOfWeek.FRIDAY, 9, 0, 10, 30, "Pool");
        slot(club, yoga, DayOfWeek.SUNDAY, 8, 0, 9, 0, "Studio A");
        slot(club, yoga, DayOfWeek.WEDNESDAY, 8, 0, 9, 0, "Studio A");
        slot(club, crossfit, DayOfWeek.MONDAY, 19, 0, 20, 0, "Studio B");
        slot(club, crossfit, DayOfWeek.THURSDAY, 19, 0, 20, 0, "Studio B");

        Member omar = new StandardMember("Omar Hassan", "omar.hassan@mail.com", "01012345678", yearsAgo(30), 500);
        Member sara = new PremiumMember("Sara Ali", "sara.ali@mail.com", "01023456789", yearsAgo(35), 2500);
        Member youssef = new StudentMember("Youssef Nabil", "youssef.nabil@mail.com", "01034567890",
                yearsAgo(20), "ASU-2023-1187", 300);
        Member nour = new StudentMember("Nour Khaled", "nour.khaled@mail.com", "01045678901",
                yearsAgo(21), "ASU-2022-0954", 150);
        Member mahmoud = new StandardMember("Mahmoud Ibrahim", "mahmoud.ibrahim@mail.com", "01056789012",
                yearsAgo(41), 800);
        Member laila = new PremiumMember("Laila Mostafa", "laila.mostafa@mail.com", "01067890123", yearsAgo(28), 4000);
        Member hassan = new StandardMember("Hassan Tarek", "hassan.tarek@mail.com", "01078901234", yearsAgo(25));
        Member farida = new StudentMember("Farida Sherif", "farida.sherif@mail.com", "01089012345",
                yearsAgo(19), "ASU-2024-0312", 50);
        Member ali = new PremiumMember("Ali Raafat", "ali.raafat@mail.com", "01090123456", yearsAgo(50), 1200);
        Member mariam = new StandardMember("Mariam Wael", "mariam.wael@mail.com", "01101234567", yearsAgo(33), 200);
        for (Member member : new Member[] {omar, sara, youssef, nour, mahmoud, laila, hassan, farida, ali, mariam}) {
            club.addMember(member);
        }

        club.enroll(omar, football);
        club.enroll(omar, crossfit);
        club.enroll(sara, tennis);
        club.enroll(sara, swimming);
        club.enroll(sara, yoga);
        club.enroll(youssef, football);
        club.enroll(youssef, basketball);
        club.enroll(nour, yoga);
        club.enroll(nour, tennis);
        club.enroll(mahmoud, swimming);
        club.enroll(laila, tennis);
        club.enroll(laila, crossfit);
        club.enroll(laila, yoga);
        club.enroll(laila, swimming);
        club.enroll(hassan, basketball);
        club.enroll(farida, yoga);
        club.enroll(ali, tennis);
        club.enroll(ali, football);
        club.enroll(mariam, swimming);

        club.pay(new CashPayment(omar, omar.getAmountDue()));
        club.pay(new WalletPayment(sara, 1000));
        club.pay(new CashPayment(mahmoud, mahmoud.getAmountDue()));
    }

    private static void slot(Club club, SportActivity activity, DayOfWeek day,
                             int startHour, int startMinute, int endHour, int endMinute,
                             String location) throws ClubException {
        club.addTimeSlot(activity, new TimeSlot(day, LocalTime.of(startHour, startMinute),
                LocalTime.of(endHour, endMinute), location));
    }

    private static LocalDate yearsAgo(int years) {
        return LocalDate.now().minusYears(years).minusDays(40);
    }
}
