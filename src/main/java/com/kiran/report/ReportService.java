package com.kiran.report;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    @FunctionalInterface
    private interface Step { void run() throws Exception; }

    private final ReportFileGenerator generator;
    private final EmailService email;
    private final S3Uploader s3;
    private final SftpUploader sftp;
    private final ReportRunRepository runs;
    private final ReportProperties props;

    public ReportService(ReportFileGenerator generator, EmailService email, S3Uploader s3,
                         SftpUploader sftp, ReportRunRepository runs, ReportProperties props) {
        this.generator = generator; this.email = email; this.s3 = s3;
        this.sftp = sftp; this.runs = runs; this.props = props;
    }

    public ReportRun run(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) throw new IllegalArgumentException("'to' must not be before 'from'");
        ReportRun run = new ReportRun();
        run.setFromDate(from); run.setToDate(to);
        List<String> notes = new ArrayList<>();
        try {
            GeneratedReport report = generator.generate(from, to);
            run.setCsvFile(report.csv().toString());
            run.setTxtFile(report.txt().toString());
            notes.add("generated " + report.count() + " rows");

            boolean ok = true;
            ok &= step("email", props.getEmail().isEnabled(), () -> email.send(report), notes);
            ok &= step("s3", props.getS3().isEnabled(), () -> s3.upload(report.csv(), report.txt()), notes);
            ok &= step("sftp", props.getSftp().isEnabled(), () -> sftp.upload(report.csv(), report.txt()), notes);
            run.setStatus(ok ? "SUCCESS" : "PARTIAL");
        } catch (IOException e) {
            log.error("Report generation failed for {} to {}", from, to, e);
            notes.add("generation failed: " + e.getMessage());
            run.setStatus("FAILED");
        }
        run.setDetails(String.join("; ", notes));
        run.setFinishedAt(Instant.now());
        log.info("Report run {} to {} finished: {} ({})", from, to, run.getStatus(), run.getDetails());
        return runs.save(run);
    }

    /** One failing channel must not stop the others, so each step is isolated. */
    private boolean step(String name, boolean enabled, Step step, List<String> notes) {
        if (!enabled) { notes.add(name + " skipped (disabled)"); return true; }
        try {
            step.run();
            notes.add(name + " ok");
            return true;
        } catch (Exception e) {
            log.error("Step '{}' failed", name, e);
            notes.add(name + " FAILED: " + e.getMessage());
            return false;
        }
    }

    public List<ReportRun> recentRuns() { return runs.findTop20ByOrderByIdDesc(); }
}
