package sportsclub.model.person;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

/** Abstract superclass of everyone in the club (members and coaches). */

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{8,15}$");

    private static int nextId = 1;

    private final int id;
    private String name;
    private String email;
    private String phone;
    private LocalDate birthDate;

    public Person(String name, String email, String phone, LocalDate birthDate) {
        this.name = validateName(name);
        this.email = validateEmail(email);
        this.phone = validatePhone(phone);
        this.birthDate = validateBirthDate(birthDate);
        this.id = generateId();
    }

    public Person(String name, String email, String phone) {
        this(name, email, phone, LocalDate.now().minusYears(18));
    }

    private static synchronized int generateId() {
        return nextId++;
    }

    public static synchronized void setNextId(int next) {
        if (next < 1) {
            throw new IllegalArgumentException("Next id must be at least 1");
        }
        nextId = next;
    }

    public static synchronized int getNextId() {
        return nextId;
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        return name.trim();
    }

    private static String validateEmail(String email) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        return email.trim();
    }

    private static String validatePhone(String phone) {
        if (phone == null || !PHONE.matcher(phone.trim()).matches()) {
            throw new IllegalArgumentException("Invalid phone (8-15 digits, optional +): " + phone);
        }
        return phone.trim();
    }

    private static LocalDate validateBirthDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Birth date is required");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Birth date cannot be in the future");
        }
        return date;
    }

    public static int calculateAge(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public abstract String getRole();

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getBirthDate() { return birthDate; }
    public int getAge() { return calculateAge(birthDate); }

    public void setName(String name) { this.name = validateName(name); }
    public void setEmail(String email) { this.email = validateEmail(email); }
    public void setPhone(String phone) { this.phone = validatePhone(phone); }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = validateBirthDate(birthDate); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        return id == ((Person) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " [" + getRole() + "]";
    }
}
