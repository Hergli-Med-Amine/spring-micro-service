package com.library.loan.service;

import com.library.loan.dto.LoanRequestDTO;
import com.library.loan.dto.LoanResponseDTO;

import java.util.List;

public interface LoanService {
    List<LoanResponseDTO> findAll();
    LoanResponseDTO findById(Long id);
    List<LoanResponseDTO> findByMember(Long memberId);
    LoanResponseDTO borrow(LoanRequestDTO request);
    LoanResponseDTO returnBook(Long loanId);
}
