package sportsclub.model.person;

import sportsclub.exception.InsufficientBalanceException;
import sportsclub.model.Payable;
import sportsclub.model.activity.SportActivity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Abstract superclass of all member tiers. A member owns a wallet and a list of activities. */
public abstract class Member extends Person implements Payable {
    private static final long serialVersionUID = 1L;

    public static final double BASE_MONTHLY_FEE = 300.0;

    private static int totalMembers = 0;

    private double walletBalance;
    private final List<SportActivity> activities = new ArrayList<>();

    public Member(String name, String email, String phone, LocalDate birthDate) {
        this(name, email, phone, birthDate, 0.0);
    }

    public Member(String name, String email, String phone, LocalDate birthDate, double initialBalance) {
        super(name, email, phone, birthDate);
        if (initialBalance < 0 || Double.isNaN(initialBalance)) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.walletBalance = initialBalance;
        incrementTotal();
    }

    private static synchronized void incrementTotal() {
        totalMembers++;
    }

    public static synchronized int getTotalMembers() {
        return totalMembers;
    }

    public static synchronized void memberRemoved() {
        if (totalMembers > 0) {
            totalMembers--;
        }
    }

    public static synchronized void setTotalMembers(int total) {
        if (total < 0) {
            throw new IllegalArgumentException("Total cannot be negative");
        }
        totalMembers = total;
    }

    public abstract double getMonthlyFee();

    public abstract double getDiscountRate();

    public abstract int getMaxActivities();

    public synchronized double getWalletBalance() {
        return walletBalance;
    }

    public synchronized void deposit(double amount) {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Deposit must be a positive amount");
        }
        walletBalance += amount;
    }

    public synchronized void withdraw(double amount) throws InsufficientBalanceException {
        if (!(amount > 0) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("Withdrawal must be a positive amount");
        }
        if (amount > walletBalance) {
            throw new InsufficientBalanceException("Insufficient balance: need " + amount
                    + " but wallet has " + walletBalance);
        }
        walletBalance -= amount;
    }

    public List<SportActivity> getActivities() {
        return Collections.unmodifiableList(activities);
    }

    public void addActivity(SportActivity activity) {
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null");
        }
        if (activities.contains(activity)) {
            throw new IllegalArgumentException("Already enrolled in " + activity.getName());
        }
        if (activities.size() >= getMaxActivities()) {
            throw new IllegalStateException(getRole() + " can join at most " + getMaxActivities() + " activities");
        }
        activities.add(activity);
    }

    public void removeActivity(SportActivity activity) {
        if (!activities.remove(activity)) {
            throw new IllegalArgumentException("Not enrolled in that activity");
        }
    }

    @Override
    public double getAmountDue() {
        double total = getMonthlyFee();
        for (SportActivity activity : activities) {
            total += activity.getFeeFor(this);
        }
        return total;
    }

    @Override
    public String getPayableName() {
        return getName();
    }

    @Override
    public String toString() {
        return super.toString() + " wallet=" + getWalletBalance();
    }
}
