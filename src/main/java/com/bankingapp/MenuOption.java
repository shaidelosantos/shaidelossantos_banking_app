package com.bankingapp;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.Scanner;


public abstract class MenuOption {

    protected final Scanner scanner;
    protected final AccountService accountService;
    protected final AccountDisplay accountDisplay = new AccountDisplay();
    protected final DecimalFormat money = new DecimalFormat("₱#,##0.00");

    protected MenuOption(Scanner scanner, AccountService accountService) {
        this.scanner = scanner;
        this.accountService = accountService;
    }


    public abstract String getTitle();
    public abstract void start();


    protected String askAccountNumber(String prompt, String label) {
        System.out.print(prompt);
        String accountNumber = scanner.nextLine().trim();

        if (accountNumber.isEmpty()) {
            System.out.println(label + " cannot be empty!");
            return null;
        }
        return accountNumber;
    }

    protected void askAndVerifyPin(String accountNumber) throws SQLException {
        while (true) {
            System.out.print("Enter your 6-digit PIN: ");
            String pin = scanner.nextLine().trim();

            if (!pin.matches("\\d{6}")) {
                System.out.println("Invalid PIN! Please enter exactly 6 digits.");
            } else if (accountService.verifyPin(accountNumber, pin)) {
                return;
            } else {
                System.out.println("Incorrect PIN! Please try again.");
            }
        }
    }


    protected BigDecimal askAmount(String prompt) {
        while (true) {
            System.out.print(prompt);

            try {
                BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Amount must be greater than zero.");
                } else if (amount.scale() > 2) {
                    System.out.println("Amount can have at most 2 decimal places.");
                } else {
                    return amount;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }
}