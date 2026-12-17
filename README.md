# Automated Report Generation & Distribution System

A Spring Boot application that generates transaction reports (CSV and text) on a schedule, emails them using a reusable HTML template, and delivers the files to Amazon S3 and SFTP servers.

```
Spring Scheduler (cron) / POST /api/reports/run
        |
   ReportService -> ReportFileGenerator -> CSV + TXT in ./reports
        |-- EmailService  (Thymeleaf template + attachments)
        |-- S3Uploader    (AWS SDK v2, server-side encryption)
        |-- SftpUploader  (JSch, host key verification)
        '-- every run is saved in ReportRun (status SUCCESS / PARTIAL / FAILED)
```

## Features
- **Scheduling:** `@Scheduled` cron from `report.cron` (default every day at 07:00, previous day's data) plus a manual REST trigger.
- **Reports:** CSV (with CSV-injection protection) and a text summary with totals and counts per status.
- **Email:** reusable template in `templates/email/report-email.html`, recipients from config, reports attached.
- **Secure delivery:** S3 with AES256 server-side encryption and credentials from the AWS default chain; SFTP with known-hosts verification.
- **Validation:** `@Validated` configuration properties, request parameter checks (`to` must not be before `from`).
- **Error handling:** each delivery channel is isolated, so one failure gives status PARTIAL and does not stop the others; `@ExceptionHandler` returns clean JSON errors.
- **Logging:** SLF4J logs for every step, plus the run history API.
- **Tests:** JUnit 5 + Mockito for report generation and CSV escaping.

## Run
```
mvn spring-boot:run
```
All delivery channels are disabled by default, so it works locally and writes files to `./reports`.

```
curl -X POST 'localhost:8080/api/reports/run?from=2026-12-01&to=2026-12-07'
curl localhost:8080/api/reports/runs
```
Turn on channels in `application.properties` (`report.email.enabled`, `report.s3.enabled`, `report.sftp.enabled`) and fill in the matching settings. Keep passwords in environment variables, not in the file.

H2 holds demo transactions (seeded at startup); point `spring.datasource.*` at your own database and entity to use real data.

## Next improvements
Retry with backoff on failed uploads, ShedLock to stop duplicate runs on multiple instances, Testcontainers/LocalStack integration tests, PostgreSQL.
