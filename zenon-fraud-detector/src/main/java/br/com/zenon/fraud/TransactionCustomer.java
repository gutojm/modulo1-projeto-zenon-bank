package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCustomer(String name, BigDecimal oldBalance, BigDecimal newBalance) {
  public TransactionCustomer {
    Objects.requireNonNull(name);
    Objects.requireNonNull(oldBalance);
    Objects.requireNonNull(newBalance);

    if (name.isEmpty()) throw new IllegalArgumentException("name deve estar preenchido");
    if (oldBalance.signum() < 0) throw new IllegalArgumentException("oldBalance menor que zero");
    if (newBalance.signum() < 0) throw new IllegalArgumentException("newBalance menor que zero");
  }
}
