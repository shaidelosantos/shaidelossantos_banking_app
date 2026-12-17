package com.bankingapp;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Withdraw extends MenuOption {

    public Withdraw(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "Withdraw";
    }

    @Override
    public void start() {

        System.out.println("\n====================================");
        System.out.println("           WITHDRAW MONEY");
        System.out.println("====================================");

        try {
            String accountNumber = askAccountNumber("Enter Account Number: ", "Account number");
            if (accountNumber == null) {
                return;
            }

            if (accountService.getAccountByNumber(accountNumber) == null) {
                System.out.println("Account does not exist!");
                return;
            }

            askAndVerifyPin(accountNumber);

            BigDecimal amount = askAmount("Enter Withdrawal Amount: ");

            AccountService.WithdrawalResult result =
                    accountService.withdrawAccount(accountNumber, amount);

            switch (result) {
                case SUCCESS:
                    System.out.println("\n====================================");
                    System.out.println("       WITHDRAWAL SUCCESSFUL!");
                    System.out.println("====================================");
                    System.out.println("Account Number: " + accountNumber);
                    System.out.println("Withdrawal Amount: " + money.format(amount));
                    System.out.println("Your withdrawal has been processed.");
                    break;

                case ACCOUNT_NOT_FOUND:
                    System.out.println("Account does not exist!");
                    break;

                case INSUFFICIENT_FUNDS:
                    System.out.println("Insufficient balance!");
                    System.out.println("Withdrawal cancelled.");
                    break;

                case ERROR:
                    System.out.println("Withdrawal failed due to a database error.");
                    break;
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}