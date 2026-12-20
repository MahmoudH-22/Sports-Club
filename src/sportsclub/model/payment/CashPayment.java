package sportsclub.model.payment;

import sportsclub.model.person.Member;

public class CashPayment extends Payment {
    private static final long serialVersionUID = 1L;

    public CashPayment(Member member, double amount) {
        super(member, amount);
    }

    @Override
    public synchronized Receipt process() {
        requirePending();
        return markPaid();
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }

    @Override
    public double getProcessingFee() {
        return 0;
    }
}
