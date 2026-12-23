package br.com.zenon;

import br.com.zenon.fraud.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

      try {
          IO.println("\n------ Tratamento de erros\n");
          List<Transaction> transactions = TransactionIngestor.read("data/paysim_with_bad_data.csv", 1000);
          IO.println(transactions.size());
          transactions.stream().limit(10).forEach(IO::println);

          IO.println("\n------ Analise de fraudes\n");
          transactions = TransactionIngestor.read("data/PS_20174392719_1491204439457_log.csv", 50_000);
          IO.println("Fraud count: " + FraudAnalyzer.fraudCount(transactions));
          IO.println("Biggest frauds: ");
          FraudAnalyzer.biggestFrauds(transactions,3).forEach(IO::println);
          IO.println("Biggest fraudulent customers: ");
          IO.println(FraudAnalyzer.biggestFraudulentCustomers(transactions, 5));
          IO.println("Total loss: " + FraudAnalyzer.totalLoss(transactions));
          IO.println("Fraud count by type: ");
          IO.println(FraudAnalyzer.fraudCountByType(transactions));

          IO.println("\n------ Temp de busca list\n");
          TransactionRepository transactionRepository = new TransactionListRepository("data/PS_20174392719_1491204439457_log.csv", 100_000);
          medeBusca(transactionRepository);

          IO.println("\n------ Temp de busca map\n");
          transactionRepository = new TransactionMapRepository("data/PS_20174392719_1491204439457_log.csv", 100_000);
          medeBusca(transactionRepository);

          IO.println("\n------ Processamento com streams\n");

          try (Stream<Transaction> stream = TransactionIngestor.lazyRead("data/PS_20174392719_1491204439457_log.csv")) {
              record Totals(long totalTransactions, long totalFrauds, BigDecimal totalAmount) {
                  Totals sum(Transaction t) {
                      return new Totals(
                              totalTransactions + 1,
                              totalFrauds + (t.isFraud() ? 1 : 0),
                              t.amount() != null ? totalAmount.add(t.amount()) : totalAmount
                      );
                  }

                  Totals combine(Totals outro) {
                      return new Totals(
                              totalTransactions + outro.totalTransactions,
                              totalFrauds + outro.totalFrauds,
                              totalAmount.add(outro.totalAmount)
                      );
                  }
              }

              Totals totals = stream.reduce(
                      new Totals(0, 0, BigDecimal.ZERO),
                      Totals::sum,
                      Totals::combine
              );

              System.out.println("Total de transações: " + totals.totalTransactions());
              System.out.println("Total de fraudes: " + totals.totalFrauds());
              System.out.println("Valor total: " + totals.totalAmount());
          }

      }
      catch (Exception e) {
          System.out.println(e.getMessage());
      }



    }

    private static void medeBusca(TransactionRepository transactionRepository) {
        long start = System.nanoTime();
        transactionRepository.find("C1231006815");
        IO.println("Tempo C1231006815: " + (System.nanoTime() - start));

        start = System.nanoTime();
        transactionRepository.find("C12345");
        IO.println("Tempo C12345: " + (System.nanoTime() - start));
    }
}