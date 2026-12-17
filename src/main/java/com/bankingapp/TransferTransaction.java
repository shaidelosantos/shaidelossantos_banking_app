package com.bankingapp;

public class TransferTransaction extends Transaction {

    @Override public String getType()            { return "TRANSFER"; }
    @Override public String getReferencePrefix() { return "TRF-"; }
}