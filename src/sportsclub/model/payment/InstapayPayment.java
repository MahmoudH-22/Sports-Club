package sportsclub.model.payment;

import sportsclub.model.person.Member;


public class InstapayPayment extends Payment {
    private static final long serialVersionUID = 1L;

    public static final double FEE_RATE = 0.001;

    private final String instapayAddress;

    public InstapayPayment(Member member, double amount, String instapayAddress) {
        super(member, amount);
        if (instapayAddress == null || !instapayAddress.matches("[\\w.\\-]+@\\w+")) {
            throw new IllegalArgumentException(
                    "Enter a valid Instapay address, for example name@instapay");
        }
        this.instapayAddress = instapayAddress;
    }

    @Override
    public synchronized Receipt process() {
        requirePending();
        return markPaid();
    }

    @Override
    public String getMethodName() {
        return "Instapay";
    }

    @Override
    public double getProcessingFee() {
        return getAmount() * FEE_RATE;
    }

    public String getInstapayAddress() {
        return instapayAddress;
    }

    @Override
    public String toString() {
        return super.toString() + " (" + instapayAddress + ")";
    }
}
