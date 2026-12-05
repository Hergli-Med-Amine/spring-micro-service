package com.library.member.mapper;

import com.library.member.dto.MemberRequestDTO;
import com.library.member.dto.MemberResponseDTO;
import com.library.member.entity.Member;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class MemberMapper {

    public Member toEntity(MemberRequestDTO dto) {
        return Member.builder()
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .email(dto.email())
                .phone(dto.phone())
                .membershipType(dto.membershipType())
                .membershipDate(LocalDate.now())
                .active(true)
                .build();
    }

    public void updateEntity(Member member, MemberRequestDTO dto) {
        member.setFirstName(dto.firstName());
        member.setLastName(dto.lastName());
        member.setEmail(dto.email());
        member.setPhone(dto.phone());
        member.setMembershipType(dto.membershipType());
    }

    public MemberResponseDTO toDto(Member m) {
        return new MemberResponseDTO(
                m.getId(),
                m.getFirstName() + " " + m.getLastName(),
                m.getEmail(),
                m.getPhone(),
                m.getMembershipType(),
                m.getMembershipType().getMaxLoans(),
                m.getMembershipDate(),
                m.isActive());
    }
}
