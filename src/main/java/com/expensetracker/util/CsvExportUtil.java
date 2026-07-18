package com.expensetracker.util;

import com.expensetracker.entity.Expense;
import com.expensetracker.entity.Income;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class CsvExportUtil {

    private CsvExportUtil() {
    }

    public static byte[] expensesToCsv(List<Expense> expenses) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                     CSVFormat.DEFAULT.builder()
                             .setHeader("Date", "Category", "Amount", "Description")
                             .build())) {

            for (Expense e : expenses) {
                printer.printRecord(
                        e.getDate(),
                        e.getCategory().getName(),
                        e.getAmount(),
                        e.getDescription() != null ? e.getDescription() : ""
                );
            }
            printer.flush();
            return out.toByteArray();
        }
    }

    public static byte[] incomeToCsv(List<Income> incomes) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8),
                     CSVFormat.DEFAULT.builder()
                             .setHeader("Date", "Category", "Amount", "Description")
                             .build())) {

            for (Income i : incomes) {
                printer.printRecord(
                        i.getDate(),
                        i.getCategory().getName(),
                        i.getAmount(),
                        i.getDescription() != null ? i.getDescription() : ""
                );
            }
            printer.flush();
            return out.toByteArray();
        }
    }
}
