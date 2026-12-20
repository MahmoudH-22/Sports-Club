package sportsclub.model.person;

import java.time.LocalDate;

public class StandardMember extends Member {
    private static final long serialVersionUID = 1L;

    public StandardMember(String name, String email, String phone, LocalDate birthDate) {
        super(name, email, phone, birthDate);
    }

    public StandardMember(String name, String email, String phone, LocalDate birthDate, double initialBalance) {
        super(name, email, phone, birthDate, initialBalance);
    }

    @Override public double getMonthlyFee() { return BASE_MONTHLY_FEE; }
    @Override public double getDiscountRate() { return 0.0; }
    @Override public int getMaxActivities() { return 2; }
    @Override public String getRole() { return "Standard Member"; }
}
