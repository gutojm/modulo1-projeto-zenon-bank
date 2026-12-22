package br.com.zenon.fraud;

import java.util.List;
import java.util.Optional;

public class TransactionListRepository implements TransactionRepository {
    private final List<Transaction> transactions;

    public TransactionListRepository (String inputFile, int limit) throws Exception {
        transactions = TransactionIngestor.read(inputFile, limit);
    }

    public Optional<Transaction> find(String originCustomer) {
        return transactions.stream().filter(t -> originCustomer.equals(t.origin().name())).findFirst();
    }
}
