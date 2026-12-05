package com.library.loan.service;

import com.library.loan.client.BookRestClient;
import com.library.loan.client.MemberRestClient;
import com.library.loan.dto.LoanRequestDTO;
import com.library.loan.dto.LoanResponseDTO;
import com.library.loan.entity.Loan;
import com.library.loan.entity.LoanStatus;
import com.library.loan.exception.BusinessException;
import com.library.loan.exception.ResourceNotFoundException;
import com.library.loan.mapper.LoanMapper;
import com.library.loan.model.Book;
import com.library.loan.model.Member;
import com.library.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private static final int DEFAULT_DURATION_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookRestClient bookRestClient;
    private final MemberRestClient memberRestClient;
    private final LoanMapper loanMapper;

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDTO> findAll() {
        return loanRepository.findAll().stream().map(this::enrich).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponseDTO findById(Long id) {
        return enrich(getLoan(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDTO> findByMember(Long memberId) {
        Member member = memberRestClient.getMember(memberId);   // 404 si l'adhérent n'existe pas
        return loanRepository.findByMemberId(memberId).stream()
                .map(l -> loanMapper.toDto(l, safeGetBook(l.getBookId()), member))
                .toList();
    }

    /**
     * Exemple de communication synchrone entre micro-services :
     * 1. GET  member-service /api/members/{id}       -> l'adhérent existe-t-il et est-il actif ?
     * 2. PUT  book-service   /api/books/{id}/borrow  -> réserve un exemplaire (409 si plus de stock)
     * 3. Enregistrement local de l'emprunt.
     */
    @Override
    public LoanResponseDTO borrow(LoanRequestDTO request) {
        Member member = memberRestClient.getMember(request.memberId());
        if (!member.active()) {
            throw new BusinessException("L'adhérent " + member.fullName() + " est inactif");
        }
        long ongoing = loanRepository.countByMemberIdAndStatus(member.id(), LoanStatus.ONGOING);
        if (ongoing >= member.maxLoans()) {
            throw new BusinessException("Limite d'emprunts atteinte (" + member.maxLoans() + ")");
        }
        if (loanRepository.existsByMemberIdAndBookIdAndStatus(member.id(), request.bookId(), LoanStatus.ONGOING)) {
            throw new BusinessException("L'adhérent a déjà emprunté ce livre");
        }

        Book book = bookRestClient.borrowCopy(request.bookId());

        int duration = request.durationDays() != null ? request.durationDays() : DEFAULT_DURATION_DAYS;
        LocalDate today = LocalDate.now();
        Loan loan = Loan.builder()
                .bookId(book.id())
                .memberId(member.id())
                .loanDate(today)
                .dueDate(today.plusDays(duration))
                .status(LoanStatus.ONGOING)
                .build();
        try {
            loan = loanRepository.saveAndFlush(loan);
        } catch (RuntimeException e) {
            // compensation : on rend l'exemplaire si l'enregistrement local échoue
            log.error("Échec d'enregistrement de l'emprunt, compensation sur book-service", e);
            bookRestClient.returnCopy(book.id());
            throw e;
        }
        return loanMapper.toDto(loan, book, member);
    }

    @Override
    public LoanResponseDTO returnBook(Long loanId) {
        Loan loan = getLoan(loanId);
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessException("Cet emprunt a déjà été retourné");
        }
        Book book = bookRestClient.returnCopy(loan.getBookId());
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());
        return loanMapper.toDto(loan, book, safeGetMember(loan.getMemberId()));
    }

    private Loan getLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emprunt introuvable : " + id));
    }

    private LoanResponseDTO enrich(Loan loan) {
        return loanMapper.toDto(loan, safeGetBook(loan.getBookId()), safeGetMember(loan.getMemberId()));
    }

    /** En lecture, un service distant indisponible ne doit pas empêcher d'afficher l'emprunt. */
    private Book safeGetBook(Long id) {
        try {
            return bookRestClient.getBook(id);
        } catch (Exception e) {
            log.warn("book-service indisponible pour le livre {} : {}", id, e.getMessage());
            return null;
        }
    }

    private Member safeGetMember(Long id) {
        try {
            return memberRestClient.getMember(id);
        } catch (Exception e) {
            log.warn("member-service indisponible pour l'adhérent {} : {}", id, e.getMessage());
            return null;
        }
    }
}
