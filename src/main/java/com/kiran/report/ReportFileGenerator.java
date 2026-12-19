package com.kiran.report;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ReportFileGenerator {
    private final SalesTransactionRepository repo;
    private final ReportProperties props;

    public ReportFileGenerator(SalesTransactionRepository repo, ReportProperties props) {
        this.repo = repo; this.props = props;
    }

    public GeneratedReport generate(LocalDate from, LocalDate to) throws IOException {
        List<SalesTransaction> rows = repo.findByTxnDateBetweenOrderByIdAsc(from, to);
        Path dir = Path.of(props.getOutputDir());
        Files.createDirectories(dir);
        String suffix = from + "_" + to;
        Path csv = dir.resolve("transactions_" + suffix + ".csv");
        Path txt = dir.resolve("summary_" + suffix + ".txt");

        StringBuilder sb = new StringBuilder("txn_id,merchant_id,amount,status,txn_date\n");
        for (SalesTransaction t : rows) {
            sb.append(t.getId()).append(',').append(escape(t.getMerchantId())).append(',')
              .append(t.getAmount()).append(',').append(escape(t.getStatus())).append(',')
              .append(t.getTxnDate()).append('\n');
        }
        Files.writeString(csv, sb.toString(), StandardCharsets.UTF_8);

        BigDecimal total = rows.stream().map(SalesTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Long> byStatus = rows.stream().collect(
                Collectors.groupingBy(SalesTransaction::getStatus, TreeMap::new, Collectors.counting()));
        StringBuilder summary = new StringBuilder()
                .append("Transaction Summary ").append(from).append(" to ").append(to).append('\n')
                .append("Total transactions: ").append(rows.size()).append('\n')
                .append("Total amount: ").append(total).append('\n');
        byStatus.forEach((k, v) -> summary.append("  ").append(k).append(": ").append(v).append('\n'));
        Files.writeString(txt, summary.toString(), StandardCharsets.UTF_8);

        return new GeneratedReport(csv, txt, rows.size(), total, from, to);
    }

    /** Quotes a CSV field when needed and neutralises spreadsheet formula injection. */
    static String escape(String v) {
        if (v == null) return "";
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) v = "'" + v;
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) return "\"" + v.replace("\"", "\"\"") + "\"";
        return v;
    }
}
