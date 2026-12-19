package com.kiran.report;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Getter @Setter @NoArgsConstructor
public class SalesTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String merchantId;
    private BigDecimal amount;
    private String status;
    private LocalDate txnDate;
}
