package com.michael.bosea;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Loan(long id, String borrower, String lender, String purpose,
                   long principal, long fee, LocalDate due, long paid) {
    public long total() { return Math.addExact(principal, fee); }
    public long balance() { return total() - paid; }
    public String status(LocalDate today) {
        return balance() == 0 ? "Paid" : due.isBefore(today) ? "Overdue" : "Active";
    }
    public static long cents(String input) {
        try {
            long amount = new BigDecimal(input.strip()).movePointRight(2).longValueExact();
            if (amount < 0 || amount > 100_000_000L) throw new IllegalArgumentException("Amount must be $0–$1,000,000.");
            return amount;
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException("Enter a valid amount with up to two decimal places.");
        }
    }
    public static void validate(String borrower, String lender, String purpose, long principal, long fee, LocalDate due) {
        if (borrower == null || borrower.isBlank() || lender == null || lender.isBlank() ||
            purpose == null || purpose.isBlank() || borrower.length() > 80 || lender.length() > 80 || purpose.length() > 160)
            throw new IllegalArgumentException("Enter borrower, lender and purpose (maximum 80/80/160 characters).");
        if (borrower.strip().equalsIgnoreCase(lender.strip())) throw new IllegalArgumentException("Borrower and lender must be different.");
        if (principal <= 0 || principal > 100_000_000L || fee < 0 || fee > 100_000_000L || due == null)
            throw new IllegalArgumentException("Enter a positive principal, valid fixed fee and due date.");
    }
}
