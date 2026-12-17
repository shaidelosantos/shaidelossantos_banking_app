package com.bankingapp;

import java.text.DecimalFormat;
import java.util.List;

public class AccountDisplay {

    private final DecimalFormat money = new DecimalFormat("₱#,##0.00");

    public void displayAccountDetails(Account account) {
        System.out.println("\n====================================");
        System.out.println("        ACCOUNT INFORMATION");
        System.out.println("====================================");
        printAccountLines(account);
    }

    public void displayBalance(Account account) {
        System.out.println("\n====================================");
        System.out.println("           BALANCE INQUIRY");
        System.out.println("====================================");
        printAccountLines(account);
    }

    public void displayAccountCreated(Account account) {
        displayAccountDetails(account);
        System.out.println("Account created successfully!");
        System.out.println("====================================");
    }

    public void displayAllAccounts(List<Account> accounts) {
        System.out.println("\n==============================================================");
        System.out.println("                    REGISTERED BANK ACCOUNTS");
        System.out.println("==============================================================");
        System.out.println("Total No of Accounts: " + accounts.size());

        if (accounts.isEmpty()) {
            System.out.println("\nNo registered accounts found.");
            System.out.println("==============================================================");
            return;
        }

        System.out.printf("%-18s %-25s %15s%n", "ACCOUNT NUMBER", "ACCOUNT HOLDER", "BALANCE");
        System.out.println("--------------------------------------------------------------");

        for (Account account : accounts) {
            System.out.printf("%-18s %-25s %15s%n",
                    account.getAccountNumber(),
                    account.getFullName(),
                    money.format(account.getBalance()));
        }

        System.out.println("==============================================================");
    }

    private void printAccountLines(Account account) {
        System.out.println("Account Number    : " + account.getAccountNumber());
        System.out.println("Account Name      : " + account.getFullName());
        System.out.println("Current Balance   : " + money.format(account.getBalance()));
        System.out.println("====================================");
    }
}