package com.carrental.car.dto;

import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.FuelType;
import com.carrental.car.entity.Gearbox;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** DTO d'entrée : données saisies par l'administrateur (le statut est géré par le métier). */
public record CarRequestDTO(
        @NotBlank @Size(max = 20) String registrationNumber,
        @NotBlank @Size(max = 50) String brand,
        @NotBlank @Size(max = 50) String model,
        @Min(1990) @Max(2100) int manufactureYear,
        @NotNull FuelType fuelType,
        @NotNull Gearbox gearbox,
        @NotNull CarCategory category,
        @Min(2) @Max(9) int seats,
        @PositiveOrZero int mileage,
        @NotNull @DecimalMin(value = "1.0") BigDecimal dailyPrice) {
}
