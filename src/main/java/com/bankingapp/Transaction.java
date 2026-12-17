package com.bankingapp;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class Transaction {

    private String transactionReference;
    private String accountNumber;
    private BigDecimal amount;
    private Timestamp transactionDate;
    private String referenceAccount;
    private BigDecimal balanceAfter;


    public abstract String getType();
    public abstract String getReferencePrefix();


    public void prepare(String accountNumber, BigDecimal amount, BigDecimal balanceAfter) {
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionReference = getReferencePrefix()
                + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
}