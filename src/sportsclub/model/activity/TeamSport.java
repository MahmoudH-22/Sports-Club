package sportsclub.model.activity;

import sportsclub.model.person.Coach;

public class TeamSport extends SportActivity {

    private static final long serialVersionUID = 1L;

    private int teamSize;
    private double fieldRentalFee;

  
    public TeamSport(String name, int capacity, double baseFee, Coach coach,
                     int teamSize, double fieldRentalFee) {
        super(name, capacity, baseFee, coach);   // constructor chaining
        this.teamSize = validateTeamSize(teamSize);
        this.fieldRentalFee = validateFee(fieldRentalFee, "Field rental fee");
    }

    private static int validateTeamSize(int size) {
        if (size < 2) {
            throw new IllegalArgumentException("Team size must be at least 2");
        }
        return size;
    }

    public int getTeamSize() { return teamSize; }
    public double getFieldRentalFee() { return fieldRentalFee; }
    public void setTeamSize(int teamSize) { this.teamSize = validateTeamSize(teamSize); }
    public void setFieldRentalFee(double fee) { this.fieldRentalFee = validateFee(fee, "Field rental fee"); }

    @Override
    public double calculateMonthlyCost() {
        return getBaseFee() + fieldRentalFee / teamSize;
    }

    @Override
    public String getCategory() {
        return "Team";
    }
}
