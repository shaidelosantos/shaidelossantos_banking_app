package com.bankingapp;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BankingMenu {

    private final Scanner scanner = new Scanner(System.in);

    private final List<MenuOption> options = new ArrayList<>();

    public BankingMenu() {
        AccountService accountService = new AccountService();

        options.add(new CreateAccount(scanner, accountService));
        options.add(new BalanceInquiry(scanner, accountService));
        options.add(new ListAccounts(scanner, accountService));
        options.add(new Deposit(scanner, accountService));
        options.add(new Withdraw(scanner, accountService));
        options.add(new Transfer(scanner, accountService));
        options.add(new TransactionHistory(scanner, accountService));
    }

    public void displayMenu() {

        int choice = -1;

        while (choice != 0) {
            printMenu();

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input!");
                choice = -1;
                continue;
            }

            if (choice == 0) {
                System.out.println("Thank you for using our Banking Application!");
            } else if (choice >= 1 && choice <= options.size()) {
                options.get(choice - 1).start();
            } else {
                System.out.println("Invalid choice! Please select 0-" + options.size() + ".");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n====================================");
        System.out.println("        BANKING APPLICATION");
        System.out.println("====================================");

        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i).getTitle());
        }

        System.out.println("0. Exit");
        System.out.println("====================================");
        System.out.print("Enter your choice: ");
    }
}