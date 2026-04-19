package com.pipeline.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "risk_records")
@Data
@NoArgsConstructor
public class RiskRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String accountId;

    @Column(nullable = false)
    private LocalDate reportingDate;

    private BigDecimal exposure;
    private BigDecimal liquidityBuffer;
    private String currency;

    // Computed fields populated by the batch processor
    private BigDecimal liquidityRatioLCR;
    private BigDecimal netStableRatioNSFR;
    private String riskTier;   // LOW / MEDIUM / HIGH / CRITICAL
    private boolean processed;
}
