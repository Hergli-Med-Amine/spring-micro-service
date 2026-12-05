package com.library.loan.mapper;

import com.library.loan.dto.LoanResponseDTO;
import com.library.loan.entity.Loan;
import com.library.loan.entity.LoanStatus;
import com.library.loan.model.Book;
import com.library.loan.model.Member;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class LoanMapper {

    public LoanResponseDTO toDto(Loan loan, Book book, Member member) {
        boolean overdue = loan.getStatus() == LoanStatus.ONGOING && LocalDate.now().isAfter(loan.getDueDate());
        return new LoanResponseDTO(
                loan.getId(),
                loan.getBookId(),
                book != null ? book.title() : null,
                loan.getMemberId(),
                member != null ? member.fullName() : null,
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus(),
                overdue);
    }
}
