package com.capitec.fraud.service;

public class DuplicateTransactionException extends RuntimeException {
    public DuplicateTransactionException(String externalTransactionId) {
        super("Transaction already exists: " + externalTransactionId);
    }
}