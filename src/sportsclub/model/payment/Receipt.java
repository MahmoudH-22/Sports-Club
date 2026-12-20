package sportsclub.model.payment;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


public final class Receipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int paymentId;
    private final String memberName;
    private final double amount;
    private final double fee;
    private final String method;
    private final LocalDateTime timestamp;

    public Receipt(int paymentId, String memberName, double amount, double fee,
                   String method, LocalDateTime timestamp) {
        this.paymentId = paymentId;
        this.memberName = memberName;
        this.amount = amount;
        this.fee = fee;
        this.method = method;
        this.timestamp = timestamp;
    }

    public int getPaymentId() { return paymentId; }
    public String getMemberName() { return memberName; }
    public double getAmount() { return amount; }
    public double getFee() { return fee; }
    public double getTotal() { return amount + fee; }
    public String getMethod() { return method; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        String line = "==================================";
        return String.format(Locale.US,
                "%s%n      SPORTS CLUB RECEIPT%n%s%n"
                + "Receipt no. : %d%n"
                + "Member      : %s%n"
                + "Method      : %s%n"
                + "Amount      : %.2f EGP%n"
                + "Fee         : %.2f EGP%n"
                + "TOTAL       : %.2f EGP%n"
                + "Date        : %s%n%s",
                line, line, paymentId, memberName, method, amount, fee, getTotal(),
                timestamp.format(FORMAT), line);
    }
}
