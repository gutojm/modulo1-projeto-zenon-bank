package br.com.zenon;

import br.com.zenon.fraud.FraudAnalyzer;
import br.com.zenon.fraud.Transaction;
import br.com.zenon.fraud.TransactionIngestor;

import java.util.List;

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
          transactions = TransactionIngestor.read("data/PS_20174392719_1491204439457_log.csv", 50000);
          IO.println("Fraud count: " + FraudAnalyzer.fraudCount(transactions));
          IO.println("Biggest frauds: ");
          FraudAnalyzer.biggestFrauds(transactions,3).forEach(IO::println);
          IO.println("Biggest fraudulent customers: ");
          IO.println(FraudAnalyzer.biggestFraudulentCustomers(transactions, 5));
          IO.println("Total loss: " + FraudAnalyzer.totalLoss(transactions));
          IO.println("Fraud count by type: ");
          IO.println(FraudAnalyzer.fraudCountByType(transactions));
      }
      catch (Exception e) {
          System.out.println(e.getMessage());
      }



    }
}