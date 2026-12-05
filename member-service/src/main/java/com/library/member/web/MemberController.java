package com.library.member.web;

import com.library.member.dto.MemberRequestDTO;
import com.library.member.dto.MemberResponseDTO;
import com.library.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public List<MemberResponseDTO> findAll() {
        return memberService.findAll();
    }

    @GetMapping("/{id}")
    public MemberResponseDTO findById(@PathVariable Long id) {
        return memberService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MemberResponseDTO create(@Valid @RequestBody MemberRequestDTO request) {
        return memberService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MemberResponseDTO update(@PathVariable Long id, @Valid @RequestBody MemberRequestDTO request) {
        return memberService.update(id, request);
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public MemberResponseDTO activate(@PathVariable Long id) {
        return memberService.setActive(id, true);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public MemberResponseDTO deactivate(@PathVariable Long id) {
        return memberService.setActive(id, false);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}
