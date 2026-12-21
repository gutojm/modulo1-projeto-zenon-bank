package br.com.zenon.fraud;

import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.*;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;

public class TransactionIngestor {
    public static List<Transaction> read(String inputFile, int maxRows) throws CsvValidationException, IOException {
        List<Transaction> transactions = new ArrayList<>();

        try (var reader = new CSVReaderHeaderAware(new FileReader(inputFile))) {
            Map<String, String> row;

            while (((row = reader.readMap()) != null) && (maxRows-- != 0)) {
                try {
                    Transaction transaction = parseTransaction(row);

                    transactions.add(transaction);
                } catch (Exception e) {
                    System.err.println(String.format("Erro: %s: %s",row,e.getMessage()));
                }
            }
        }

        return transactions;

    }

    private static Transaction parseTransaction(Map<String,String> row) {
        var step = Integer.parseInt(row.get("step"));
        var type = TransactionType.valueOf(row.get("type"));
        var amount = new BigDecimal(row.get("amount"));
        var nameOrig = row.get("nameOrig");
        var oldBalanceOrig = new BigDecimal(row.get("oldbalanceOrg"));
        var newBalanceOrig = new BigDecimal(row.get("newbalanceOrig"));
        var nameDest = row.get("nameDest");
        var oldBalanceDest = new BigDecimal(row.get("oldbalanceDest"));
        var newBalanceDest = new BigDecimal(row.get("newbalanceDest"));
        var isFraud = row.get("isFraud").equals("1");
        var isFlaggedFraud = row.get("isFlaggedFraud").equals("1");

        return new Transaction(step,type,amount,new TransactionCustomer(nameOrig,oldBalanceOrig,newBalanceOrig)
              ,new TransactionCustomer(nameDest,oldBalanceDest,newBalanceDest),isFraud,isFlaggedFraud);
    }
}
