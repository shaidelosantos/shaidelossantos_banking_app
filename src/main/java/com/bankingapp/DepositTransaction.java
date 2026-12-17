package com.bankingapp;

public class DepositTransaction extends Transaction {

    @Override public String getType()            { return "DEPOSIT"; }
    @Override public String getReferencePrefix() { return "DEP-"; }
}