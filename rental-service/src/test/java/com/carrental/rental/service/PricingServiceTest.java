package com.carrental.rental.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PricingServiceTest {

    final PricingService pricing = new PricingService(new BigDecimal("0.20"));
    final LocalDate start = LocalDate.of(2026, 12, 1);
    final LocalDate plannedEnd = LocalDate.of(2026, 12, 4); // 3 jours

    @Test
    void estimate_isDaysTimesDailyPrice() {
        assertThat(pricing.estimate(new BigDecimal("90.00"), start, plannedEnd)).isEqualByComparingTo("270.00");
    }

    @Test
    void finalPrice_onTimeOrEarly_isEstimate() {
        assertThat(pricing.finalPrice(new BigDecimal("90.00"), start, plannedEnd, plannedEnd)).isEqualByComparingTo("270.00");
        assertThat(pricing.finalPrice(new BigDecimal("90.00"), start, plannedEnd, start.plusDays(1))).isEqualByComparingTo("270.00");
    }

    @Test
    void finalPrice_lateDaysAreChargedWithPenalty() {
        // 3 x 90 + 2 jours de retard x 108 = 486
        assertThat(pricing.finalPrice(new BigDecimal("90.00"), start, plannedEnd, plannedEnd.plusDays(2)))
                .isEqualByComparingTo("486.00");
    }
}
