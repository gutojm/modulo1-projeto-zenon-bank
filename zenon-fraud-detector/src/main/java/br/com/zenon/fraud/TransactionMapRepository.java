package br.com.zenon.fraud;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {
    private final Map<String,Transaction> transactions;

    public TransactionMapRepository (String inputFile, int limit) throws Exception {
        transactions = TransactionIngestor.read(inputFile, limit).stream().collect(Collectors.toMap(t -> t.origin().name(), t -> t));
    }

    public Optional<Transaction> find(String originCustomer) {
        return Optional.ofNullable(transactions.get(originCustomer));
    }

}
