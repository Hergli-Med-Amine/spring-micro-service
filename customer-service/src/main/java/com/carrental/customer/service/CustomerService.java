package com.carrental.customer.service;

import com.carrental.customer.dto.CustomerRequestDTO;
import com.carrental.customer.dto.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {
    List<CustomerResponseDTO> findAll(String lastName);
    CustomerResponseDTO findById(Long id);
    CustomerResponseDTO create(CustomerRequestDTO request);
    CustomerResponseDTO update(Long id, CustomerRequestDTO request);
    CustomerResponseDTO setBlacklisted(Long id, boolean blacklisted);
    void delete(Long id);
}
