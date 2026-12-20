package sportsclub.model.person;

import java.time.LocalDate;

public class PremiumMember extends Member {
    private static final long serialVersionUID = 1L;

    public PremiumMember(String name, String email, String phone, LocalDate birthDate) {
        super(name, email, phone, birthDate);
    }

    public PremiumMember(String name, String email, String phone, LocalDate birthDate, double initialBalance) {
        super(name, email, phone, birthDate, initialBalance);
    }

    @Override public double getMonthlyFee() { return BASE_MONTHLY_FEE * 2; }
    @Override public double getDiscountRate() { return 0.20; }
    @Override public int getMaxActivities() { return 6; }
    @Override public String getRole() { return "Premium Member"; }
}
