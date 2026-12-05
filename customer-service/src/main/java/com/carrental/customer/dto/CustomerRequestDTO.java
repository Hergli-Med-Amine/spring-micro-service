package com.carrental.customer.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CustomerRequestDTO(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Size(max = 20) String idCardNumber,
        @NotBlank @Email String email,
        @Pattern(regexp = "^[+0-9 ]{6,20}$", message = "numéro de téléphone invalide") String phone,
        @NotNull @Past LocalDate birthDate,
        @NotBlank @Size(max = 30) String licenseNumber,
        @NotNull @PastOrPresent LocalDate licenseIssueDate) {
}
