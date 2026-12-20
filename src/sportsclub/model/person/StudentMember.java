package sportsclub.model.person;

import java.time.LocalDate;

/** Cheaper tier for students under 26. Needs a University ID. */
public class StudentMember extends Member {
    private static final long serialVersionUID = 1L;
    public static final int MAX_AGE = 26;
    private static final double STUDENT_DISCOUNT = 0.30;

    private String universityId;

    public StudentMember(String name, String email, String phone, LocalDate birthDate, String universityId) {
        this(name, email, phone, birthDate, universityId, 0.0);
    }

    public StudentMember(String name, String email, String phone, LocalDate birthDate,
                         String universityId, double initialBalance) {
      
        super(name, email, phone, validateStudent(birthDate, universityId), initialBalance);
        this.universityId = universityId.trim();
    }

    private static LocalDate validateStudent(LocalDate birthDate, String universityId) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Birth date is required");
        }
        checkAge(birthDate);
        validateUniversityId(universityId);
        return birthDate;
    }

    private static void checkAge(LocalDate birthDate) {
        if (calculateAge(birthDate) >= MAX_AGE) {
            throw new IllegalArgumentException("Student members must be under " + MAX_AGE);
        }
    }

    private static String validateUniversityId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("University ID is required for students");
        }
        return id.trim();
    }

    public String getUniversityId() { return universityId; }

    public void setUniversityId(String universityId) {
        this.universityId = validateUniversityId(universityId);
    }

    @Override
    public void setBirthDate(LocalDate birthDate) {
        if (birthDate != null) {
            checkAge(birthDate);          
        }
        super.setBirthDate(birthDate);    
    }

    @Override public double getMonthlyFee() { return BASE_MONTHLY_FEE * (1 - STUDENT_DISCOUNT); }
    @Override public double getDiscountRate() { return 0.10; }
    @Override public int getMaxActivities() { return 3; }
    @Override public String getRole() { return "Student Member"; }
}
