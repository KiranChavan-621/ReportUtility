package com.kiran.report;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Audit record of every report execution. */
@Entity @Getter @Setter @NoArgsConstructor
public class ReportRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String status;          // SUCCESS, PARTIAL, FAILED
    private String csvFile;
    private String txtFile;
    @Column(columnDefinition = "TEXT") private String details;
    private Instant startedAt = Instant.now();
    private Instant finishedAt;
}
