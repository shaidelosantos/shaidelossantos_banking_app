package com.bankingapp;

public class WithdrawalTransaction extends Transaction {

    @Override public String getType()            { return "WITHDRAWAL"; }
    @Override public String getReferencePrefix() { return "WTH-"; }
}