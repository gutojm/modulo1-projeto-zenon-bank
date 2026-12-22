package br.com.zenon.fraud;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Map.Entry.comparingByValue;

public class FraudAnalyzer {
    public static List<Transaction> fraudTransactions(List<Transaction> transactions) {
        return transactions.stream().filter(Transaction::isFraud).toList();
    }

    public static long fraudCount(List<Transaction> transactions) {
        return transactions.stream().filter(Transaction::isFraud).count();
    }

    public static List<Transaction> biggestFrauds(List<Transaction> transactions, long limit) {
        return transactions.stream().filter(Transaction::isFraud).sorted((t1, t2) -> t2.amount().compareTo(t1.amount())).limit(limit).toList();
    }

    public static Map<String, BigDecimal> biggestFraudulentCustomers(List<Transaction> transactions, long limit) {
        return transactions.stream().filter(Transaction::isFraud)
                .collect(Collectors.groupingBy(
                        t -> t.origin().name(),
                        Collectors.reducing(BigDecimal.ZERO,Transaction::amount,BigDecimal::add)
                )).entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    public static BigDecimal totalLoss(List<Transaction> transactions) {
        return transactions.stream().filter(Transaction::isFraud).map(Transaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Map<TransactionType, Long> fraudCountByType(List<Transaction> transactions) {
        return transactions.stream().filter(Transaction::isFraud)
                .collect(Collectors.groupingBy(
                        Transaction::type,
                        Collectors.counting()
                )).entrySet().stream().sorted(Map.Entry.<TransactionType, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

}
