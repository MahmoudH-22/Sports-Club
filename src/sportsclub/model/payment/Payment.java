package sportsclub.model.payment;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Locale;
import sportsclub.exception.PaymentException;
import sportsclub.model.person.Member;


public abstract class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private static int nextId = 1;

    private static synchronized int generateId() {
        return nextId++;
    }

    public static synchronized void setNextId(int next) {
        if (next < 1) {
            throw new IllegalArgumentException("Next id must be at least 1");
        }
        nextId = next;
    }

    private final int id;
    private final Member member;
    private final double amount;
    private final LocalDateTime date;
    private PaymentStatus status = PaymentStatus.PENDING;

    
    protected Payment(Member member, double amount) {
        if (member == null) {
            throw new IllegalArgumentException("A payment needs a member");
        }
        if (!(amount > 0)) {   
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        this.id = generateId();
        this.member = member;
        this.amount = amount;
        this.date = LocalDateTime.now();
    }

    // ---------- what every payment method must define ----------

    public abstract Receipt process() throws PaymentException;

    public abstract String getMethodName();

    public abstract double getProcessingFee();


    public double getTotal() {
        return amount + getProcessingFee();
    }

   
    public synchronized void refund() {
        if (status != PaymentStatus.PAID) {
            throw new IllegalStateException(
                    "Payment #" + id + " cannot be refunded because its status is " + status);
        }
        onRefund();                       
        status = PaymentStatus.REFUNDED;  
    }

    protected void onRefund() {
    }

    protected final void requirePending() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment #" + id + " cannot be processed because its status is " + status);
        }
    }

    protected final Receipt markPaid() {
        status = PaymentStatus.PAID;
        return new Receipt(id, member.getName(), amount, getProcessingFee(),
                getMethodName(), LocalDateTime.now());
    }


    public int getId() { return id; }
    public Member getMember() { return member; }
    public double getAmount() { return amount; }
    public LocalDateTime getDate() { return date; }
    public PaymentStatus getStatus() { return status; }


    @Override
    public String toString() {
        return String.format(Locale.US, "Payment #%d [%s] %s - %.2f EGP (fee %.2f) - %s",
                id, getMethodName(), member.getName(), amount, getProcessingFee(), status);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Payment && ((Payment) o).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
