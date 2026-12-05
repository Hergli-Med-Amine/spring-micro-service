package com.library.loan.service;

import com.library.loan.client.BookRestClient;
import com.library.loan.client.MemberRestClient;
import com.library.loan.dto.LoanRequestDTO;
import com.library.loan.dto.LoanResponseDTO;
import com.library.loan.entity.Loan;
import com.library.loan.entity.LoanStatus;
import com.library.loan.exception.BusinessException;
import com.library.loan.mapper.LoanMapper;
import com.library.loan.model.Book;
import com.library.loan.model.Member;
import com.library.loan.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock LoanRepository loanRepository;
    @Mock BookRestClient bookRestClient;
    @Mock MemberRestClient memberRestClient;

    LoanServiceImpl service;

    final Member activeMember = new Member(1L, "Amine Ben Salah", "a@x.com", 3, true);
    final Book book = new Book(10L, "123", "Clean Code", "R. Martin", 1, true);

    @BeforeEach
    void setUp() {
        service = new LoanServiceImpl(loanRepository, bookRestClient, memberRestClient, new LoanMapper());
    }

    @Test
    void borrow_createsLoanAndReservesCopy() {
        when(memberRestClient.getMember(1L)).thenReturn(activeMember);
        when(bookRestClient.borrowCopy(10L)).thenReturn(book);
        when(loanRepository.saveAndFlush(any(Loan.class))).thenAnswer(inv -> {
            Loan l = inv.getArgument(0);
            l.setId(5L);
            return l;
        });

        LoanResponseDTO dto = service.borrow(new LoanRequestDTO(10L, 1L, 7));

        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.bookTitle()).isEqualTo("Clean Code");
        assertThat(dto.memberName()).isEqualTo("Amine Ben Salah");
        assertThat(dto.dueDate()).isEqualTo(LocalDate.now().plusDays(7));
        assertThat(dto.status()).isEqualTo(LoanStatus.ONGOING);
        verify(bookRestClient).borrowCopy(10L);
    }

    @Test
    void borrow_refusedForInactiveMember() {
        when(memberRestClient.getMember(2L)).thenReturn(new Member(2L, "X", "x@x.com", 3, false));

        assertThatThrownBy(() -> service.borrow(new LoanRequestDTO(10L, 2L, null)))
                .isInstanceOf(BusinessException.class);
        verifyNoInteractions(bookRestClient);
    }

    @Test
    void borrow_refusedWhenLimitReached() {
        when(memberRestClient.getMember(1L)).thenReturn(activeMember);
        when(loanRepository.countByMemberIdAndStatus(1L, LoanStatus.ONGOING)).thenReturn(3L);

        assertThatThrownBy(() -> service.borrow(new LoanRequestDTO(10L, 1L, null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Limite");
        verifyNoInteractions(bookRestClient);
    }

    @Test
    void returnBook_releasesCopy() {
        Loan loan = Loan.builder().id(5L).bookId(10L).memberId(1L)
                .loanDate(LocalDate.now()).dueDate(LocalDate.now().plusDays(14))
                .status(LoanStatus.ONGOING).build();
        when(loanRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(bookRestClient.returnCopy(10L)).thenReturn(book);
        when(memberRestClient.getMember(1L)).thenReturn(activeMember);

        LoanResponseDTO dto = service.returnBook(5L);

        assertThat(dto.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(dto.returnDate()).isEqualTo(LocalDate.now());
        verify(bookRestClient).returnCopy(10L);
    }
}
