package com.bankingapp;

import java.sql.Connection;

public class Main {

    public static void main(String[] args) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                System.out.println("Unable to connect to database!");
                return;
            }

            BankingMenu menu = new BankingMenu();
            menu.displayMenu();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}