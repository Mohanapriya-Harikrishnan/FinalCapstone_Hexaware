package com.evcharging.util;

import com.evcharging.entity.Invoice;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Optional extra: writes invoices to a CSV file. */
public class InvoiceCsvWriter {

    private InvoiceCsvWriter() {
    }

    public static void write(Path file, List<Invoice> invoices) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            out.write("invoice_id,session_id,rate_per_kwh,amount,issued_at");
            out.newLine();
            for (Invoice i : invoices) {
                out.write(i.getInvoiceId() + "," + i.getSessionId() + "," + i.getRatePerKwh() + ","
                        + i.getAmount() + "," + i.getIssuedAt());
                out.newLine();
            }
        }
    }
}
