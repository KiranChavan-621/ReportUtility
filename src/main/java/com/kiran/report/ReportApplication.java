package com.kiran.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(ReportProperties.class)
public class ReportApplication {
    public static void main(String[] args) { SpringApplication.run(ReportApplication.class, args); }

    /** Demo data for the last 7 days so reports are not empty. Replace with your real data source. */
    @Bean
    CommandLineRunner seed(SalesTransactionRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            String[] statuses = {"SUCCESS", "SUCCESS", "SUCCESS", "FAILED", "PENDING"};
            List<SalesTransaction> rows = new ArrayList<>();
            for (int i = 0; i < 35; i++) {
                SalesTransaction t = new SalesTransaction();
                t.setMerchantId("M00" + (i % 3 + 1));
                t.setAmount(BigDecimal.valueOf(100 + (i * 137L) % 4900));
                t.setStatus(statuses[i % statuses.length]);
                t.setTxnDate(LocalDate.now().minusDays(i % 7));
                rows.add(t);
            }
            repo.saveAll(rows);
        };
    }
}
