package com.carrental.car.dto;

import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.CarStatus;
import com.carrental.car.entity.FuelType;
import com.carrental.car.entity.Gearbox;

import java.math.BigDecimal;

/** DTO de sortie exposé par la couche présentation. */
public record CarResponseDTO(
        Long id,
        String registrationNumber,
        String brand,
        String model,
        String label,
        int manufactureYear,
        FuelType fuelType,
        Gearbox gearbox,
        CarCategory category,
        int seats,
        int mileage,
        BigDecimal dailyPrice,
        CarStatus status,
        boolean available) {
}
