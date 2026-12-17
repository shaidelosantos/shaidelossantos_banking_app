package com.bankingapp;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class CreateAccount extends MenuOption {

    public CreateAccount(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "Create Account";
    }

    @Override
    public void start() {

        System.out.println("\n====================================");
        System.out.println("           CREATE ACCOUNT");
        System.out.println("====================================");

        String firstName = askRequired("Enter First Name: ", "First Name");

        System.out.print("Enter Middle Name (optional): ");
        String middleName = scanner.nextLine().trim();
        if (middleName.isEmpty()) {
            middleName = null;
        }

        String lastName = askRequired("Enter Last Name: ", "Last Name");
        String pin = askPin();
        BigDecimal initialDeposit = askInitialDeposit();

        Account account = Account.openNew(firstName, middleName, lastName, pin, initialDeposit);

        try {
            if (accountService.createAccount(account)) {
                accountDisplay.displayAccountCreated(account);
            }
        } catch (SQLException e) {
            System.out.println("Error creating account!");
            e.printStackTrace();
        }
    }

    private String askRequired(String prompt, String fieldName) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }
            System.out.println(fieldName + " cannot be empty! Please try again.");
        }
    }

    private String askPin() {
        while (true) {
            System.out.print("Create 6-digit PIN: ");
            String pin = scanner.nextLine().trim();

            if (pin.matches("\\d{6}")) {
                return pin;
            }
            System.out.println("Invalid PIN! Please enter exactly 6 digits.");
        }
    }

    private BigDecimal askInitialDeposit() {
        while (true) {
            System.out.print("Enter Initial Deposit: ");

            try {
                BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

                if (amount.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Initial deposit must be zero or greater!");
                } else if (amount.scale() > 2) {
                    System.out.println("Only two decimal places are allowed!");
                } else {
                    return amount;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount! Please enter a valid number.");
            }
        }
    }
}