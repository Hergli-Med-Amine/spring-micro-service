package com.carrental.customer.repository;

import com.carrental.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
    boolean existsByIdCardNumber(String idCardNumber);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByEmailAndIdNot(String email, Long id);
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
}
