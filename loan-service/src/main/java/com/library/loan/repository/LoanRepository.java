package com.library.loan.repository;

import com.library.loan.entity.Loan;
import com.library.loan.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberId(Long memberId);
    List<Loan> findByStatus(LoanStatus status);
    long countByMemberIdAndStatus(Long memberId, LoanStatus status);
    boolean existsByMemberIdAndBookIdAndStatus(Long memberId, Long bookId, LoanStatus status);
}
