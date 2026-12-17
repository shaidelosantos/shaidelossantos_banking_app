package com.bankingapp;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Deposit extends MenuOption {

    public Deposit(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "Deposit";
    }

    @Override
    public void start() {

        System.out.println("\n========== DEPOSIT MONEY ==========");

        String accountNumber = askAccountNumber("Enter Account Number: ", "Account number");
        if (accountNumber == null) {
            return;
        }

        BigDecimal amount = askAmount("Enter Deposit Amount: ₱");

        try {
            BigDecimal newBalance = accountService.deposit(accountNumber, amount);

            if (newBalance == null) {
                System.out.println("\nAccount not found!");
                System.out.println("Please check the account number.");
                return;
            }

            System.out.println("\nDeposit successful!");
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Deposit Amount: " + money.format(amount));
            System.out.println("New Balance: " + money.format(newBalance));

        } catch (SQLException e) {
            System.out.println("\nAn error occurred while processing the deposit.");
            e.printStackTrace();
        }
    }
}