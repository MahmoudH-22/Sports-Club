package sportsclub.model.person;

import java.time.LocalDate;

/** A coach who also runs a department and gets a fixed bonus. */
public class HeadCoach extends Coach {
    private static final long serialVersionUID = 1L;

    private String department;
    private double bonus;

    public HeadCoach(String name, String email, String phone, LocalDate birthDate,
                     double hourlyRate, String department, double bonus) {
        super(name, email, phone, birthDate, hourlyRate);   
        this.department = validateDepartment(department);
        this.bonus = validateBonus(bonus);
    }

    private static String validateDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty");
        }
        return department.trim();
    }

    private static double validateBonus(double bonus) {
        if (bonus < 0 || Double.isNaN(bonus)) {
            throw new IllegalArgumentException("Bonus cannot be negative");
        }
        return bonus;
    }

    public String getDepartment() { return department; }
    public double getBonus() { return bonus; }
    public void setDepartment(String department) { this.department = validateDepartment(department); }
    public void setBonus(double bonus) { this.bonus = validateBonus(bonus); }

    @Override
    public double calculateSalary() {
        return super.calculateSalary() + bonus;
    }

    @Override
    public String getRole() { return "Head Coach"; }

    @Override
    public String toString() {
        return super.toString() + " dept=" + department;
    }
}
