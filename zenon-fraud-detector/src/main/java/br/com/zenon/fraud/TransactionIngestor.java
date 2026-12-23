package br.com.zenon.fraud;

import java.io.FileReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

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

    public static Stream<Transaction> lazyRead(String inputFile, int maxRows) throws CsvValidationException, IOException {
        var reader = new CSVReaderHeaderAware(Files.newBufferedReader(Path.of(inputFile)));

        Iterator<Map<String, String>> iterator = new Iterator<>() {
            private Map<String, String> nextRow = readNext();

            private Map<String, String> readNext() {
                try {
                    return reader.readMap();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                } catch (CsvValidationException e) {
                    throw new RuntimeException(e);
                }
            }

            @Override
            public boolean hasNext() {
                return nextRow != null;
            }

            @Override
            public Map<String, String> next() {
                if (nextRow == null) {
                    throw new NoSuchElementException();
                }
                Map<String, String> current = nextRow;
                nextRow = readNext();
                return current;
            }
        };

        Stream<Map<String, String>> rowStream = StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(iterator, Spliterator.ORDERED | Spliterator.NONNULL),
                false
        );

        if (maxRows >= 0) {
            rowStream = rowStream.limit(maxRows);
        }

        return rowStream
                .map(row -> {
                    try {
                        return parseTransaction(row);
                    } catch (Exception e) {
                        System.err.printf("Erro: %s: %s%n", row, e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .onClose(() -> {
                    try {
                        reader.close();
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });

    }

    public static Stream<Transaction> lazyRead(String inputFile) throws CsvValidationException, IOException {
        return lazyRead(inputFile, -1);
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
