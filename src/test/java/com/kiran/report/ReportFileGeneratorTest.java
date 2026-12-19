package com.kiran.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportFileGeneratorTest {

    private SalesTransaction txn(long id, String merchant, String amount, String status) {
        SalesTransaction t = new SalesTransaction();
        t.setId(id); t.setMerchantId(merchant); t.setAmount(new BigDecimal(amount));
        t.setStatus(status); t.setTxnDate(LocalDate.of(2026, 12, 1));
        return t;
    }

    @Test
    void generatesCsvAndSummary(@TempDir Path dir) throws Exception {
        SalesTransactionRepository repo = mock(SalesTransactionRepository.class);
        when(repo.findByTxnDateBetweenOrderByIdAsc(any(), any()))
                .thenReturn(List.of(txn(1, "M001", "100", "SUCCESS"), txn(2, "M002", "250", "FAILED")));
        ReportProperties props = new ReportProperties();
        props.setOutputDir(dir.toString());

        GeneratedReport r = new ReportFileGenerator(repo, props)
                .generate(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1));

        assertEquals(2, r.count());
        assertEquals(new BigDecimal("350"), r.total());
        assertEquals(3, Files.readAllLines(r.csv()).size());          // header + 2 rows
        assertTrue(Files.readString(r.txt()).contains("Total transactions: 2"));
    }

    @Test
    void escapesCsvAndBlocksFormulaInjection() {
        assertEquals("\"a,b\"", ReportFileGenerator.escape("a,b"));
        assertEquals("'=SUM(A1)", ReportFileGenerator.escape("=SUM(A1)"));
    }
}
