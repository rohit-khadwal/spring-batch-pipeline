package com.pipeline;

import com.pipeline.model.RiskRecord;
import com.pipeline.processor.RiskComputationProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RiskComputationProcessorTest {

    private RiskComputationProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new RiskComputationProcessor();
    }

    private RiskRecord buildRecord(String accountId, double buffer, double exposure) {
        RiskRecord r = new RiskRecord();
        r.setAccountId(accountId);
        r.setReportingDate(LocalDate.now());
        r.setLiquidityBuffer(new BigDecimal(buffer));
        r.setExposure(new BigDecimal(exposure));
        r.setCurrency("USD");
        return r;
    }

    @Test
    void lowRiskRecord_shouldBeClassifiedLow() throws Exception {
        RiskRecord result = processor.process(buildRecord("ACC-001", 1500.0, 1000.0));
        assertThat(result.getRiskTier()).isEqualTo("LOW");
        assertThat(result.getLiquidityRatioLCR()).isGreaterThan(new BigDecimal("1.20"));
        assertThat(result.isProcessed()).isTrue();
    }

    @Test
    void criticalRiskRecord_shouldBeClassifiedCritical() throws Exception {
        RiskRecord result = processor.process(buildRecord("ACC-002", 500.0, 1000.0));
        assertThat(result.getRiskTier()).isEqualTo("CRITICAL");
    }

    @Test
    void mediumRiskRecord_shouldBeClassifiedMedium() throws Exception {
        RiskRecord result = processor.process(buildRecord("ACC-003", 1100.0, 1000.0));
        assertThat(result.getRiskTier()).isEqualTo("MEDIUM");
    }

    @Test
    void zeroExposure_shouldReturnZeroLCR() throws Exception {
        RiskRecord result = processor.process(buildRecord("ACC-004", 1000.0, 0.0));
        assertThat(result.getLiquidityRatioLCR()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
