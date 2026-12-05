package com.library.member.dto;

import com.library.member.entity.MembershipType;

import java.time.LocalDate;

public record MemberResponseDTO(
        Long id,
        String fullName,
        String email,
        String phone,
        MembershipType membershipType,
        int maxLoans,
        LocalDate membershipDate,
        boolean active) {
}
