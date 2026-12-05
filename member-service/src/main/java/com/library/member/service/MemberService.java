package com.library.member.service;

import com.library.member.dto.MemberRequestDTO;
import com.library.member.dto.MemberResponseDTO;

import java.util.List;

public interface MemberService {
    List<MemberResponseDTO> findAll();
    MemberResponseDTO findById(Long id);
    MemberResponseDTO create(MemberRequestDTO request);
    MemberResponseDTO update(Long id, MemberRequestDTO request);
    MemberResponseDTO setActive(Long id, boolean active);
    void delete(Long id);
}
