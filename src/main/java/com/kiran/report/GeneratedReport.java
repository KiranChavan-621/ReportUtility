package com.kiran.report;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;

public record GeneratedReport(Path csv, Path txt, int count, BigDecimal total, LocalDate from, LocalDate to) {}
