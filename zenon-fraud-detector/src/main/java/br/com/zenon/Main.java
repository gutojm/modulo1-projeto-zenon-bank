package br.com.zenon;

import br.com.zenon.fraud.Transaction;
import br.com.zenon.fraud.TransactionIngestor;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

      try {
          List<Transaction> transactions = TransactionIngestor.read("data/paysim_with_bad_data.csv", 1000);

          System.out.println(transactions.size());

          transactions.stream().limit(10).forEach(IO::println);
      }
      catch (Exception e) {
          System.out.println(e.getMessage());
      }



    }
}