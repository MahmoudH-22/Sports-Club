package sportsclub.model.activity;

import sportsclub.model.person.Coach;


public class FitnessClass extends SportActivity {

    private static final long serialVersionUID = 1L;

    private Intensity intensity;

    public FitnessClass(String name, int capacity, double baseFee, Coach coach, Intensity intensity) {
        super(name, capacity, baseFee, coach);
        this.intensity = validateIntensity(intensity);
    }

    private static Intensity validateIntensity(Intensity intensity) {
        if (intensity == null) {
            throw new IllegalArgumentException("Intensity is required");
        }
        return intensity;
    }

    public Intensity getIntensity() { return intensity; }
    public void setIntensity(Intensity intensity) { this.intensity = validateIntensity(intensity); }

    @Override
    public double calculateMonthlyCost() {
        return getBaseFee() * intensity.getMultiplier();
    }

    @Override
    public String getCategory() {
        return "Fitness";
    }
}
