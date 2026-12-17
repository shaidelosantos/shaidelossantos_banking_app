package com.bankingapp;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Transfer extends MenuOption {

    public Transfer(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "Transfer";
    }

    @Override
    public void start() {

        System.out.println("\n====================================");
        System.out.println("           TRANSFER MONEY");
        System.out.println("====================================");

        try {

            String sourceAccount =
                    askAccountNumber("Enter Source Account Number: ", "Source account number");
            if (sourceAccount == null) {
                return;
            }

            if (accountService.getAccountByNumber(sourceAccount) == null) {
                System.out.println("Source account does not exist!");
                return;
            }

            askAndVerifyPin(sourceAccount);

            String destinationAccount =
                    askAccountNumber("Enter Destination Account Number: ", "Destination account number");
            if (destinationAccount == null) {
                return;
            }

            if (sourceAccount.equals(destinationAccount)) {
                System.out.println("Source and destination accounts must be different!");
                return;
            }

            if (accountService.getAccountByNumber(destinationAccount) == null) {
                System.out.println("Destination account does not exist!");
                return;
            }

            BigDecimal amount = askAmount("Enter Transfer Amount: ");

            AccountService.TransferResult result =
                    accountService.transferAccount(sourceAccount, destinationAccount, amount);

            switch (result) {
                case SUCCESS:
                    System.out.println("\n====================================");
                    System.out.println("        TRANSFER SUCCESSFUL!");
                    System.out.println("====================================");
                    System.out.println("From Account: " + sourceAccount);
                    System.out.println("To Account: " + destinationAccount);
                    System.out.println("Amount: " + money.format(amount));
                    System.out.println("Your transfer has been completed.");
                    break;

                case SOURCE_NOT_FOUND:
                    System.out.println("Source account does not exist!");
                    break;

                case DESTINATION_NOT_FOUND:
                    System.out.println("Destination account does not exist!");
                    break;

                case SAME_ACCOUNT:
                    System.out.println("Cannot transfer to the same account!");
                    break;

                case INVALID_AMOUNT:
                    System.out.println("Invalid transfer amount!");
                    break;

                case INSUFFICIENT_FUNDS:
                    System.out.println("Insufficient balance!");
                    System.out.println("Transfer cancelled.");
                    break;
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}