package sportsclub.model;

/**
 * Anything the club exchanges money with: a member owes the club,
 * the club owes a coach. Each class decides what the amount means.
 * <p>
 * Shared contract (DESIGN.md section 1A): used by the dashboard totals and payments.
 */
public interface Payable {

    /** @return a member's monthly amount due, or a coach's monthly salary. */
    double getAmountDue();

    /** @return the name to show next to the amount, for example in reports. */
    String getPayableName();
}
