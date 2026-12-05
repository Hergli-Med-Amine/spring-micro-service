package com.carrental.customer.dto;

import java.time.LocalDate;

/**
 * DTO de sortie : expose des informations calculées par la couche métier
 * (âge, ancienneté du permis, éligibilité à la location) au lieu de l'entité brute.
 */
public record CustomerResponseDTO(
        Long id,
        String fullName,
        String email,
        String phone,
        int age,
        String licenseNumber,
        LocalDate licenseIssueDate,
        int licenseYears,
        boolean blacklisted,
        boolean eligibleToRent) {
}
