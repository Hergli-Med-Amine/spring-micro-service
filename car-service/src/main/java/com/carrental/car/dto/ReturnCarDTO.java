package com.carrental.car.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Envoyé par rental-service au retour d'un véhicule : nouveau kilométrage relevé. */
public record ReturnCarDTO(@NotNull @PositiveOrZero Integer mileage) {
}
