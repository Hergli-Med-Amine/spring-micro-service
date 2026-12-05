package com.carrental.customer.service;

import com.carrental.customer.dto.CustomerRequestDTO;
import com.carrental.customer.dto.CustomerResponseDTO;
import com.carrental.customer.entity.Customer;
import com.carrental.customer.exception.BusinessException;
import com.carrental.customer.exception.ResourceNotFoundException;
import com.carrental.customer.mapper.CustomerMapper;
import com.carrental.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> findAll(String lastName) {
        List<Customer> customers = (lastName == null || lastName.isBlank())
                ? customerRepository.findAll()
                : customerRepository.findByLastNameContainingIgnoreCase(lastName);
        return customers.stream().map(customerMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO findById(Long id) {
        return customerMapper.toDto(getCustomer(id));
    }

    @Override
    public CustomerResponseDTO create(CustomerRequestDTO request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email déjà utilisé : " + request.email());
        }
        if (customerRepository.existsByIdCardNumber(request.idCardNumber())) {
            throw new BusinessException("Numéro de pièce d'identité déjà enregistré");
        }
        if (customerRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new BusinessException("Numéro de permis déjà enregistré");
        }
        if (request.licenseIssueDate().isBefore(request.birthDate().plusYears(18))) {
            throw new BusinessException("Le permis ne peut pas avoir été obtenu avant 18 ans");
        }
        return customerMapper.toDto(customerRepository.save(customerMapper.toEntity(request)));
    }

    @Override
    public CustomerResponseDTO update(Long id, CustomerRequestDTO request) {
        Customer customer = getCustomer(id);
        if (customerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new BusinessException("Email déjà utilisé : " + request.email());
        }
        customerMapper.updateEntity(customer, request);
        return customerMapper.toDto(customer);
    }

    @Override
    public CustomerResponseDTO setBlacklisted(Long id, boolean blacklisted) {
        Customer customer = getCustomer(id);
        customer.setBlacklisted(blacklisted);
        return customerMapper.toDto(customer);
    }

    @Override
    public void delete(Long id) {
        customerRepository.delete(getCustomer(id));
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + id));
    }
}
