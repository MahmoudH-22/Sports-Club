package sportsclub.model.payment;

import sportsclub.exception.PaymentDeclinedException;
import sportsclub.exception.PaymentException;
import sportsclub.model.person.Member;


public class CardPayment extends Payment {
    private static final long serialVersionUID = 1L;

    public static final double FEE_RATE = 0.02;
    public static final String DECLINED_DIGITS = "0000";
    private static final long BANK_DELAY_MS = 1500;

    private final String last4Digits;

    public CardPayment(Member member, double amount, String last4Digits) {
        super(member, amount);
        if (last4Digits == null || !last4Digits.matches("\\d{4}")) {
            throw new IllegalArgumentException("Enter exactly the last 4 digits of the card");
        }
        this.last4Digits = last4Digits;
    }

   
    @Override
    public synchronized Receipt process() throws PaymentException {
        requirePending();
        try {
            Thread.sleep(BANK_DELAY_MS);      // simulated bank call
        } catch (InterruptedException e) {
            throw new PaymentException("Card processing was interrupted");
        }
        if (DECLINED_DIGITS.equals(last4Digits)) {
            throw new PaymentDeclinedException("Card ending in " + last4Digits + " was declined");
        }
        return markPaid();
    }

    @Override
    public String getMethodName() {
        return "Card";
    }

    @Override
    public double getProcessingFee() {
        return getAmount() * FEE_RATE;
    }

    public String getLast4Digits() {
        return last4Digits;
    }

    @Override
    public String toString() {
        return super.toString() + " (card **** " + last4Digits + ")";
    }
}
