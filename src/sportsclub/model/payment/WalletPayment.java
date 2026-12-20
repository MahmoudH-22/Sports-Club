package sportsclub.model.payment;

import sportsclub.exception.PaymentException;
import sportsclub.model.person.Member;

public class WalletPayment extends Payment {
    private static final long serialVersionUID = 1L;

    public WalletPayment(Member member, double amount) {
        super(member, amount);
    }

   
    @Override
    public synchronized Receipt process() throws PaymentException {
        requirePending();
        getMember().withdraw(getTotal());
        return markPaid();
    }

    @Override
    protected void onRefund() {
        getMember().deposit(getTotal());
    }

    @Override
    public String getMethodName() {
        return "Wallet";
    }

    @Override
    public double getProcessingFee() {
        return 0;
    }
}
