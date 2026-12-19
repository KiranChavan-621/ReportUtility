package com.kiran.report;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRunRepository extends JpaRepository<ReportRun, Long> {
    List<ReportRun> findTop20ByOrderByIdDesc();
}
