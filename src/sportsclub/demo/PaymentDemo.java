package sportsclub.demo;

import sportsclub.exception.InsufficientBalanceException;
import sportsclub.exception.PaymentDeclinedException;
import sportsclub.exception.PaymentException;
import java.time.LocalDate;
import sportsclub.model.payment.*;
import sportsclub.model.person.Member;
import sportsclub.model.person.StandardMember;

/**
 * Console test for Member 4 (no UI).
 * Shows polymorphism through a Payment[] and triggers every exception on purpose.
 */
public class PaymentDemo {

    /**
     * The ONLY line that depends on Member 1's constructor.
     * If StandardMember has a different constructor, change it here.
     */
    private static Member createMember() {
        return new StandardMember("Omar Hassan", "omar@club.com", "01012345678",
                LocalDate.now().minusYears(25));
    }

    public static void main(String[] args) {
        Member omar = createMember();
        omar.deposit(1000);
        System.out.println("Wallet at start: " + omar.getWalletBalance());

        // 1. Polymorphism: one loop, four behaviours (Lab 5)
        System.out.println("\n--- 1. Paying with every method through Payment[] ---");
        Payment[] payments = {
            new CashPayment(omar, 100),
            new CardPayment(omar, 200, "4242"),
            new WalletPayment(omar, 300),
            new InstapayPayment(omar, 400, "omar@instapay")
        };
        for (Payment p : payments) {
            try {
                Receipt r = p.process();          // dynamic binding picks the right process()
                System.out.println(r);
            } catch (PaymentException e) {
                System.out.println("Unexpected failure: " + e.getMessage());
            }
        }
        System.out.println("Wallet after wallet payment: " + omar.getWalletBalance()
                + "  (expected 700.0)");

        // 2. Insufficient balance
        System.out.println("\n--- 2. Insufficient wallet balance ---");
        Payment tooBig = new WalletPayment(omar, 5000);
        try {
            tooBig.process();
        } catch (InsufficientBalanceException e) {
            System.out.println("Caught InsufficientBalanceException: " + e.getMessage());
        } catch (PaymentException e) {
            System.out.println("Caught PaymentException: " + e.getMessage());
        }
        System.out.println("Status is still " + tooBig.getStatus() + " (object unchanged)");

        // 3. Declined card
        System.out.println("\n--- 3. Declined card (last digits 0000) ---");
        Payment declined = new CardPayment(omar, 150, "0000");
        try {
            declined.process();
        } catch (PaymentDeclinedException e) {
            System.out.println("Caught PaymentDeclinedException: " + e.getMessage());
        } catch (PaymentException e) {
            System.out.println("Caught PaymentException: " + e.getMessage());
        }
        System.out.println("Status is still " + declined.getStatus());

        // 4. Paying twice
        System.out.println("\n--- 4. Paying the same payment twice ---");
        try {
            payments[0].process();
        } catch (IllegalStateException e) {
            System.out.println("Caught IllegalStateException: " + e.getMessage());
        } catch (PaymentException e) {
            System.out.println("Caught PaymentException: " + e.getMessage());
        }

        // 5. Refund, then refund twice
        System.out.println("\n--- 5. Refunding (wallet money comes back) ---");
        payments[2].refund();
        System.out.println("Status: " + payments[2].getStatus()
                + ", wallet: " + omar.getWalletBalance() + "  (expected 1000.0)");
        try {
            payments[2].refund();
        } catch (IllegalStateException e) {
            System.out.println("Caught IllegalStateException: " + e.getMessage());
        }
        try {
            tooBig.refund();       // never paid, so it cannot be refunded
        } catch (IllegalStateException e) {
            System.out.println("Caught IllegalStateException: " + e.getMessage());
        }

        // 6. Invalid input
        System.out.println("\n--- 6. Invalid input ---");
        try {
            new CashPayment(omar, -5);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught IllegalArgumentException: " + e.getMessage());
        }
        try {
            new CardPayment(omar, 100, "12ab");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught IllegalArgumentException: " + e.getMessage());
        }
        try {
            new InstapayPayment(omar, 100, "omar");     // no @ in the address
        } catch (IllegalArgumentException e) {
            System.out.println("Caught IllegalArgumentException: " + e.getMessage());
        }

        System.out.println("\n--- toString() of each payment ---");
        for (Payment p : payments) {
            System.out.println(p);
        }
    }
}
