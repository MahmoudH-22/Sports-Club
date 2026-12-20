package sportsclub.model.activity;

public enum Intensity {
    LOW("Low", 1.0),
    MEDIUM("Medium", 1.2),
    HIGH("High", 1.5);

    private final String label;
    private final double multiplier;

    Intensity(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }

    @Override
    public String toString() {
        return label;
    }
}
