package com.carrental.rental.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Relevé du compteur kilométrique au retour du véhicule. */
public record ReturnRequestDTO(@NotNull @PositiveOrZero Integer mileage) {
}
