package com.expensetracker.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TransactionType {
    INCOME,
    EXPENSE;

    @JsonCreator
    public static TransactionType from(String value) {
        return value == null ? null : TransactionType.valueOf(value.trim().toUpperCase());
    }
}
