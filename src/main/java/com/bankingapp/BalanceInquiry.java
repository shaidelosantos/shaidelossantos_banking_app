package com.bankingapp;

import java.sql.SQLException;
import java.util.Scanner;

public class BalanceInquiry extends MenuOption {

    public BalanceInquiry(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "Balance Inquiry";
    }

    @Override
    public void start() {

        while (true) {
            System.out.println("\n========== BALANCE INQUIRY ==========");
            System.out.print("Enter Account Number: ");
            String accountNumber = scanner.nextLine().trim();

            try {
                Account account = accountService.getAccountByNumber(accountNumber);

                if (account != null) {
                    accountDisplay.displayBalance(account);
                    return;
                }

                System.out.println("\nERROR: Account number does not exist!");

            } catch (SQLException e) {
                System.out.println("\nDatabase error!");
                e.printStackTrace();
                return;
            }

            System.out.println("\n1. Try Again");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter choice: ");

            if (!scanner.nextLine().trim().equals("1")) {
                System.out.println("Returning to main menu...");
                return;
            }
        }
    }
}