package com.library.loan.web;

import com.library.loan.dto.LoanRequestDTO;
import com.library.loan.dto.LoanResponseDTO;
import com.library.loan.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<LoanResponseDTO> findAll() {
        return loanService.findAll();
    }

    @GetMapping("/{id}")
    public LoanResponseDTO findById(@PathVariable Long id) {
        return loanService.findById(id);
    }

    @GetMapping("/member/{memberId}")
    public List<LoanResponseDTO> findByMember(@PathVariable Long memberId) {
        return loanService.findByMember(memberId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponseDTO borrow(@Valid @RequestBody LoanRequestDTO request) {
        return loanService.borrow(request);
    }

    @PutMapping("/{id}/return")
    public LoanResponseDTO returnBook(@PathVariable Long id) {
        return loanService.returnBook(id);
    }
}
