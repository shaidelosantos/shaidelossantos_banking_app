package com.bankingapp;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    private String accountNumber;
    private String firstName;
    private String middleName;
    private String lastName;

    @Setter(AccessLevel.NONE)
    private String pinCode;

    @Setter(AccessLevel.NONE)
    private BigDecimal balance;

    public static Account openNew(String firstName, String middleName, String lastName,
                                  String pinCode, BigDecimal initialDeposit) {
        if (isBlank(firstName) || isBlank(lastName)) {
            throw new IllegalArgumentException("First and last name are required.");
        }
        if (pinCode == null || !pinCode.matches("\\d{6}")) {
            throw new IllegalArgumentException("PIN must be exactly 6 digits.");
        }
        if (initialDeposit == null || initialDeposit.signum() < 0 || initialDeposit.scale() > 2) {
            throw new IllegalArgumentException("Initial deposit must be zero or more, max 2 decimals.");
        }
        return new Account(null, firstName, middleName, lastName, pinCode, initialDeposit);
    }


    public static Account existing(String accountNumber, String firstName, String middleName,
                                   String lastName, BigDecimal balance) {
        return new Account(accountNumber, firstName, middleName, lastName, null, balance);
    }



    public void deposit(BigDecimal amount) {
        requireValidAmount(amount);
        balance = balance.add(amount);
    }

    public boolean hasSufficientFunds(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    public void withdraw(BigDecimal amount) {
        requireValidAmount(amount);
        if (!hasSufficientFunds(amount)) {
            throw new IllegalStateException("Insufficient funds.");
        }
        balance = balance.subtract(amount);
    }

    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.signum() > 0 && amount.scale() <= 2;
    }

    private static void requireValidAmount(BigDecimal amount) {
        if (!isValidAmount(amount)) {
            throw new IllegalArgumentException("Amount must be greater than zero with max 2 decimals.");
        }
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    // Combins the names into one full name
    public String getFullName() {
        String fullName = firstName;
        if (middleName != null) {
            fullName = fullName + " " + middleName;
        }
        return fullName + " " + lastName;
    }
}