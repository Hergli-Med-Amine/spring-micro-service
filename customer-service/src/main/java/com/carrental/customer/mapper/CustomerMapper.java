package com.carrental.customer.mapper;

import com.carrental.customer.dto.CustomerRequestDTO;
import com.carrental.customer.dto.CustomerResponseDTO;
import com.carrental.customer.entity.Customer;
import com.carrental.customer.service.RentalEligibilityPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerMapper {

    private final RentalEligibilityPolicy policy;

    public Customer toEntity(CustomerRequestDTO dto) {
        Customer c = new Customer();
        updateEntity(c, dto);
        c.setBlacklisted(false);
        return c;
    }

    public void updateEntity(Customer c, CustomerRequestDTO dto) {
        c.setFirstName(dto.firstName());
        c.setLastName(dto.lastName());
        c.setIdCardNumber(dto.idCardNumber());
        c.setEmail(dto.email());
        c.setPhone(dto.phone());
        c.setBirthDate(dto.birthDate());
        c.setLicenseNumber(dto.licenseNumber());
        c.setLicenseIssueDate(dto.licenseIssueDate());
    }

    public CustomerResponseDTO toDto(Customer c) {
        return new CustomerResponseDTO(
                c.getId(),
                c.getFirstName() + " " + c.getLastName(),
                c.getEmail(),
                c.getPhone(),
                policy.age(c),
                c.getLicenseNumber(),
                c.getLicenseIssueDate(),
                policy.licenseYears(c),
                c.isBlacklisted(),
                policy.isEligible(c));
    }
}
