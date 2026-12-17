package com.bankingapp;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Scanner;

public class TransactionHistory extends MenuOption {

    private static final String LINE =
            "------------------------------------------------------------------------------------------------";

    public TransactionHistory(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "Transaction History";
    }

    @Override
    public void start() {

        System.out.println("\n==============================================");
        System.out.println("              TRANSACTION HISTORY");
        System.out.println("==============================================");

        try {
            String accountNumber = askAccountNumber("Enter Account Number: ", "Account number");
            if (accountNumber == null) {
                return;
            }

            if (accountService.getAccountByNumber(accountNumber) == null) {
                System.out.println("Account does not exist!");
                return;
            }

            List<Transaction> transactions = accountService.getAccountTransactions(accountNumber);

            if (transactions.isEmpty()) {
                System.out.println("No transactions found for this account.");
                return;
            }

            DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");

            System.out.println("\nAccount Number: " + accountNumber);
            System.out.println("==============================================");
            System.out.printf("%-38s %-12s %12s %-22s %15s %15s%n",
                    "REFERENCE", "TYPE", "AMOUNT", "DATE", "REF. ACCOUNT", "BALANCE AFTER");
            System.out.println(LINE);

            for (Transaction transaction : transactions) {

                String referenceAccount = transaction.getReferenceAccount() == null
                        ? "-" : transaction.getReferenceAccount();

                String date = transaction.getTransactionDate() == null
                        ? "-" : transaction.getTransactionDate().toString();

                System.out.printf("%-25s %-12s %15s %-20s %15s %15s%n",
                        transaction.getTransactionReference(),
                        transaction.getType(),
                        "₱" + moneyFormat.format(transaction.getAmount()),
                        date,
                        referenceAccount,
                        "₱" + moneyFormat.format(transaction.getBalanceAfter()));
            }

            System.out.println(LINE);
            System.out.println("Total Transactions: " + transactions.size());

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}