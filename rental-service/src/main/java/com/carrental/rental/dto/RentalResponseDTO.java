package com.carrental.rental.dto;

import com.carrental.rental.entity.RentalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO de sortie enrichi avec les données de car-service et customer-service. */
public record RentalResponseDTO(
        Long id,
        Long carId,
        String carLabel,
        String registrationNumber,
        Long customerId,
        String customerName,
        LocalDate startDate,
        LocalDate plannedEndDate,
        LocalDate returnDate,
        BigDecimal dailyPrice,
        Integer distanceKm,
        BigDecimal estimatedPrice,
        BigDecimal finalPrice,
        RentalStatus status,
        boolean late) {
}
