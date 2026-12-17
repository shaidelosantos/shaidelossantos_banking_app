package com.bankingapp;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ListAccounts extends MenuOption {

    public ListAccounts(Scanner scanner, AccountService accountService) {
        super(scanner, accountService);
    }

    @Override
    public String getTitle() {
        return "List Accounts";
    }

    @Override
    public void start() {
        try {
            List<Account> accounts = accountService.getAllAccounts();
            accountDisplay.displayAllAccounts(accounts);
        } catch (SQLException e) {
            System.out.println("\nError retrieving accounts!");
            e.printStackTrace();
        }
    }
}