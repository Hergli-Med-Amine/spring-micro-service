package com.library.member.service;

import com.library.member.dto.MemberRequestDTO;
import com.library.member.dto.MemberResponseDTO;
import com.library.member.entity.Member;
import com.library.member.exception.BusinessException;
import com.library.member.exception.ResourceNotFoundException;
import com.library.member.mapper.MemberMapper;
import com.library.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponseDTO> findAll() {
        return memberRepository.findAll().stream().map(memberMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponseDTO findById(Long id) {
        return memberMapper.toDto(getMember(id));
    }

    @Override
    public MemberResponseDTO create(MemberRequestDTO request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email déjà utilisé : " + request.email());
        }
        return memberMapper.toDto(memberRepository.save(memberMapper.toEntity(request)));
    }

    @Override
    public MemberResponseDTO update(Long id, MemberRequestDTO request) {
        Member member = getMember(id);
        if (memberRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new BusinessException("Email déjà utilisé : " + request.email());
        }
        memberMapper.updateEntity(member, request);
        return memberMapper.toDto(member);
    }

    @Override
    public MemberResponseDTO setActive(Long id, boolean active) {
        Member member = getMember(id);
        member.setActive(active);
        return memberMapper.toDto(member);
    }

    @Override
    public void delete(Long id) {
        memberRepository.delete(getMember(id));
    }

    private Member getMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adhérent introuvable : " + id));
    }
}
