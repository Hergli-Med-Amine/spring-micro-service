package com.carrental.rental.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Tarification :
 *  - prix estimé = nb de jours prévus x prix journalier ;
 *  - au retour, les jours prévus restent dus, et chaque jour de retard est facturé
 *    au prix journalier majoré de la pénalité (20 % par défaut).
 */
@Component
public class PricingService {

    private final BigDecimal latePenaltyRate;

    public PricingService(@Value("${rental.late-penalty-rate:0.20}") BigDecimal latePenaltyRate) {
        this.latePenaltyRate = latePenaltyRate;
    }

    public BigDecimal estimate(BigDecimal dailyPrice, LocalDate start, LocalDate plannedEnd) {
        return dailyPrice.multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(start, plannedEnd)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal finalPrice(BigDecimal dailyPrice, LocalDate start, LocalDate plannedEnd, LocalDate returned) {
        BigDecimal price = estimate(dailyPrice, start, plannedEnd);
        long lateDays = Math.max(0, ChronoUnit.DAYS.between(plannedEnd, returned));
        if (lateDays > 0) {
            BigDecimal lateDayPrice = dailyPrice.multiply(BigDecimal.ONE.add(latePenaltyRate));
            price = price.add(lateDayPrice.multiply(BigDecimal.valueOf(lateDays)));
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
