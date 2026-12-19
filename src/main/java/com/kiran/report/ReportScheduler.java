package com.kiran.report;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReportScheduler {
    private static final Logger log = LoggerFactory.getLogger(ReportScheduler.class);
    private final ReportService service;
    public ReportScheduler(ReportService service) { this.service = service; }

    /** Runs on the cron in report.cron (default 07:00 daily) for yesterday's transactions. */
    @Scheduled(cron = "${report.cron}")
    public void daily() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Scheduled report starting for {}", yesterday);
        service.run(yesterday, yesterday);
    }
}
