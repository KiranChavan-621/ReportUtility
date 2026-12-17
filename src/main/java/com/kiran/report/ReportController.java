package com.kiran.report;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;
    public ReportController(ReportService service) { this.service = service; }

    /** Manual trigger: POST /api/reports/run?from=2026-12-01&to=2026-12-07 */
    @PostMapping("/run")
    public ReportRun run(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.run(from, to);
    }

    @GetMapping("/runs")
    public List<ReportRun> runs() { return service.recentRuns(); }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(ReportException.class)
    ResponseEntity<Map<String, String>> reportError(ReportException e) {
        return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
    }
}
