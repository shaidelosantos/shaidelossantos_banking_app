package com.bankingapp;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class AccountService {

    private static final String ACCOUNT_COLUMNS =
            "account_number, first_name, middle_name, last_name, balance";

    private final SecureRandom random = new SecureRandom();


    private Connection connect() throws SQLException {
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Unable to connect to database.");
        }
        return connection;
    }

    private Account makeAccount(ResultSet rs) throws SQLException {
        return Account.existing(
                rs.getString("account_number"),
                rs.getString("first_name"),
                rs.getString("middle_name"),
                rs.getString("last_name"),
                rs.getBigDecimal("balance"));
    }


    private Transaction makeTransaction(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is missing.");
        }
        switch (type.toUpperCase()) {
            case "DEPOSIT":
                return new DepositTransaction();
            case "WITHDRAWAL":
                return new WithdrawalTransaction();
            case "TRANSFER":
                return new TransferTransaction();
            default:
                throw new IllegalArgumentException("Unknown transaction type: " + type);
        }
    }

    private String generateAccountNumber() {
        StringBuilder number = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            number.append(random.nextInt(10));
        }
        return number.toString();
    }

    private boolean accountNumberExists(Connection connection, String number) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE account_number = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, number);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }


    private Account lockAccount(Connection connection, String accountNumber) throws SQLException {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts "
                + "WHERE account_number = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? makeAccount(rs) : null;
            }
        }
    }

    private void saveBalance(Connection connection, Account account) throws SQLException {
        String sql = "UPDATE accounts SET balance = ?, updated_at = NOW() "
                + "WHERE account_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, account.getBalance());
            statement.setString(2, account.getAccountNumber());
            statement.executeUpdate();
        }
    }

    private void saveTransaction(Connection connection, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(transaction_reference, account_number, transaction_type, amount, balance_after) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transaction.getTransactionReference());
            statement.setString(2, transaction.getAccountNumber());
            statement.setString(3, transaction.getType());
            statement.setBigDecimal(4, transaction.getAmount());
            statement.setBigDecimal(5, transaction.getBalanceAfter());
            statement.executeUpdate();
        }
    }

    // Create a new account
    public boolean createAccount(Account account) throws SQLException {

        String sql = "INSERT INTO accounts "
                + "(account_number, first_name, middle_name, last_name, pin_code, balance, "
                + "created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

        try (Connection connection = connect()) {

            String number = generateAccountNumber();
            while (accountNumberExists(connection, number)) {
                number = generateAccountNumber();
            }
            account.setAccountNumber(number);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, account.getAccountNumber());
                statement.setString(2, account.getFirstName());
                statement.setString(3, account.getMiddleName());
                statement.setString(4, account.getLastName());
                statement.setString(5, account.getPinCode());
                statement.setBigDecimal(6, account.getBalance());

                return statement.executeUpdate() > 0;
            }
        }
    }


    public Account getAccountByNumber(String accountNumber) throws SQLException {

        String sql = "SELECT " + ACCOUNT_COLUMNS
                + " FROM accounts WHERE account_number = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? makeAccount(rs) : null;
            }
        }
    }

    public List<Account> getAllAccounts() throws SQLException {

        List<Account> accounts = new ArrayList<>();

        String sql = "SELECT " + ACCOUNT_COLUMNS
                + " FROM accounts ORDER BY account_number ASC";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                accounts.add(makeAccount(rs));
            }
        }

        return accounts;
    }

    public boolean verifyPin(String accountNumber, String pin) throws SQLException {

        String sql = "SELECT 1 FROM accounts "
                + "WHERE account_number = ? AND pin_code = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, pin);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    //Deposit

    public BigDecimal deposit(String accountNumber, BigDecimal amount) throws SQLException {

        try (Connection connection = connect()) {

            connection.setAutoCommit(false);

            try {
                Account account = lockAccount(connection, accountNumber);
                if (account == null) {
                    connection.rollback();
                    return null;
                }

                account.deposit(amount);
                saveBalance(connection, account);

                Transaction transaction = new DepositTransaction();
                transaction.prepare(accountNumber, amount, account.getBalance());
                saveTransaction(connection, transaction);

                connection.commit();
                return account.getBalance();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    //Withdraw

    public enum WithdrawalResult {
        SUCCESS,
        ACCOUNT_NOT_FOUND,
        INSUFFICIENT_FUNDS,
        ERROR
    }

    public WithdrawalResult withdrawAccount(String accountNumber, BigDecimal amount) {

        try (Connection connection = connect()) {

            connection.setAutoCommit(false);

            try {
                Account account = lockAccount(connection, accountNumber);
                if (account == null) {
                    connection.rollback();
                    return WithdrawalResult.ACCOUNT_NOT_FOUND;
                }

                if (!account.hasSufficientFunds(amount)) {
                    connection.rollback();
                    return WithdrawalResult.INSUFFICIENT_FUNDS;
                }

                account.withdraw(amount);
                saveBalance(connection, account);

                Transaction transaction = new WithdrawalTransaction();
                transaction.prepare(accountNumber, amount, account.getBalance());
                saveTransaction(connection, transaction);

                connection.commit();
                return WithdrawalResult.SUCCESS;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                e.printStackTrace();
                return WithdrawalResult.ERROR;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return WithdrawalResult.ERROR;
        }
    }

    //Transfer

    public enum TransferResult {
        SUCCESS,
        SOURCE_NOT_FOUND,
        DESTINATION_NOT_FOUND,
        SAME_ACCOUNT,
        INVALID_AMOUNT,
        INSUFFICIENT_FUNDS
    }

    public TransferResult transferAccount(String sourceAccount,
                                          String destinationAccount,
                                          BigDecimal amount) throws SQLException {

        if (sourceAccount.equals(destinationAccount)) {
            return TransferResult.SAME_ACCOUNT;
        }
        if (!Account.isValidAmount(amount)) {
            return TransferResult.INVALID_AMOUNT;
        }

        String selectSql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts "
                + "WHERE account_number IN (?, ?) "
                + "ORDER BY account_number FOR UPDATE";

        try (Connection connection = connect()) {

            connection.setAutoCommit(false);

            try {
                Account source = null;
                Account destination = null;

                try (PreparedStatement statement = connection.prepareStatement(selectSql)) {
                    statement.setString(1, sourceAccount);
                    statement.setString(2, destinationAccount);

                    try (ResultSet rs = statement.executeQuery()) {
                        while (rs.next()) {
                            Account account = makeAccount(rs);
                            if (account.getAccountNumber().equals(sourceAccount)) {
                                source = account;
                            } else if (account.getAccountNumber().equals(destinationAccount)) {
                                destination = account;
                            }
                        }
                    }
                }

                if (source == null) {
                    connection.rollback();
                    return TransferResult.SOURCE_NOT_FOUND;
                }
                if (destination == null) {
                    connection.rollback();
                    return TransferResult.DESTINATION_NOT_FOUND;
                }
                if (!source.hasSufficientFunds(amount)) {
                    connection.rollback();
                    return TransferResult.INSUFFICIENT_FUNDS;
                }

                source.withdraw(amount);
                destination.deposit(amount);

                saveBalance(connection, source);
                saveBalance(connection, destination);

                Transaction out = new TransferTransaction();
                out.prepare(sourceAccount, amount, source.getBalance());

                Transaction in = new TransferTransaction();
                in.prepare(destinationAccount, amount, destination.getBalance());
                in.setTransactionReference(out.getTransactionReference());

                saveTransaction(connection, out);
                saveTransaction(connection, in);

                connection.commit();
                return TransferResult.SUCCESS;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    //History

    public List<Transaction> getAccountTransactions(String accountNumber) throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT "
                + "t.transaction_reference, "
                + "t.transaction_type, "
                + "t.amount, "
                + "t.created_at, "
                + "t.balance_after, "
                + "r.account_number AS reference_account "
                + "FROM transactions t "
                + "LEFT JOIN transactions r "
                + "ON t.transaction_reference = r.transaction_reference "
                + "AND t.account_number <> r.account_number "
                + "WHERE t.account_number = ? "
                + "ORDER BY t.created_at ASC";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = makeTransaction(rs.getString("transaction_type"));

                    transaction.setTransactionReference(rs.getString("transaction_reference"));
                    transaction.setAccountNumber(accountNumber);
                    transaction.setAmount(rs.getBigDecimal("amount"));
                    transaction.setTransactionDate(rs.getTimestamp("created_at"));
                    transaction.setReferenceAccount(rs.getString("reference_account"));
                    transaction.setBalanceAfter(rs.getBigDecimal("balance_after"));

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }
}