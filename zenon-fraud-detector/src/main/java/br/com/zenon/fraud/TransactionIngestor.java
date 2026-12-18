package br.com.zenon.fraud;

import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;

public class TransactionIngestor {
    public static List<Transaction> read(String inputFile, int maxRows) throws CsvValidationException, IOException {
        List<Transaction> transactions = new ArrayList<>();

        try (var reader = new CSVReaderHeaderAware(new FileReader(inputFile))) {
            Map<String, String> row;

            while (((row = reader.readMap()) != null) && (maxRows-- != 0)) {
                transactions.add(new Transaction(Integer.parseInt(row.get("step"))
                        ,TransactionType.valueOf(row.get("type"))
                        ,new BigDecimal(row.get("amount"))
                        ,new TransactionCustomer(row.get("nameOrig"),new BigDecimal(row.get("oldbalanceOrg")),new BigDecimal(row.get("newbalanceOrig")))
                        ,new TransactionCustomer(row.get("nameDest"),new BigDecimal(row.get("oldbalanceDest")),new BigDecimal(row.get("newbalanceDest")))
                        ,row.get("isFraud").equals("1")
                        ,row.get("isFlaggedFraud").equals("1")));
            }
        }

        return transactions;

    }
}
