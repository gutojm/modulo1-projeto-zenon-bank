package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(int step, TransactionType type, BigDecimal amount, TransactionCustomer origin,
                          TransactionCustomer destination, boolean isFraud, boolean isFlaggedFraud) {


    public Transaction {
        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(destination);

        if (step < 1) throw new IllegalArgumentException("step menor que um");
        if (amount.intValue() < 0) throw new IllegalArgumentException("amount menor que zero");
    }
}
