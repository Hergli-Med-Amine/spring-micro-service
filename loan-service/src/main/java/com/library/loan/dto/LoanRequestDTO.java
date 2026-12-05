package com.library.loan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LoanRequestDTO(
        @NotNull Long bookId,
        @NotNull Long memberId,
        @Min(1) @Max(60) Integer durationDays) {
}
