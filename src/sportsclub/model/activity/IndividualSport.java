package sportsclub.model.activity;

import sportsclub.model.person.Coach;

public class IndividualSport extends SportActivity {

    private static final long serialVersionUID = 1L;

    private double equipmentFee;

  
    public IndividualSport(String name, int capacity, double baseFee, Coach coach, double equipmentFee) {
        super(name, capacity, baseFee, coach);
        this.equipmentFee = validateFee(equipmentFee, "Equipment fee");
    }

    public double getEquipmentFee() { return equipmentFee; }
    public void setEquipmentFee(double fee) { this.equipmentFee = validateFee(fee, "Equipment fee"); }

    @Override
    public double calculateMonthlyCost() {
        return getBaseFee() + equipmentFee;
    }

    @Override
    public String getCategory() {
        return "Individual";
    }
}
