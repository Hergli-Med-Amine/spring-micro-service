package com.library.loan.dto;

import com.library.loan.entity.LoanStatus;

import java.time.LocalDate;

/** DTO de sortie enrichi avec les données récupérées depuis book-service et member-service. */
public record LoanResponseDTO(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status,
        boolean overdue) {
}
