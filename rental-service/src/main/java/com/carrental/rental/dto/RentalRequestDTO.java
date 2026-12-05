package com.carrental.rental.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RentalRequestDTO(
        @NotNull Long carId,
        @NotNull Long customerId,
        @NotNull @Min(1) @Max(30) Integer days) {
}
