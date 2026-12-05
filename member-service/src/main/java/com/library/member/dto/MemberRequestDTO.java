package com.library.member.dto;

import com.library.member.entity.MembershipType;
import jakarta.validation.constraints.*;

public record MemberRequestDTO(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email String email,
        @Pattern(regexp = "^[+0-9 ]{6,20}$", message = "numéro de téléphone invalide") String phone,
        @NotNull MembershipType membershipType) {
}
