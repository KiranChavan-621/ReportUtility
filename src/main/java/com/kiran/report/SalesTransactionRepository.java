package com.kiran.report;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesTransactionRepository extends JpaRepository<SalesTransaction, Long> {
    List<SalesTransaction> findByTxnDateBetweenOrderByIdAsc(LocalDate from, LocalDate to);
}
