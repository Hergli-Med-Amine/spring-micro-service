package com.carrental.customer.web;

import com.carrental.customer.dto.CustomerRequestDTO;
import com.carrental.customer.dto.CustomerResponseDTO;
import com.carrental.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public List<CustomerResponseDTO> findAll(@RequestParam(required = false) String lastName) {
        return customerService.findAll(lastName);
    }

    @GetMapping("/{id}")
    public CustomerResponseDTO findById(@PathVariable Long id) {
        return customerService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO create(@Valid @RequestBody CustomerRequestDTO request) {
        return customerService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO update(@PathVariable Long id, @Valid @RequestBody CustomerRequestDTO request) {
        return customerService.update(id, request);
    }

    @PatchMapping("/{id}/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO blacklist(@PathVariable Long id) {
        return customerService.setBlacklisted(id, true);
    }

    @PatchMapping("/{id}/whitelist")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO whitelist(@PathVariable Long id) {
        return customerService.setBlacklisted(id, false);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        customerService.delete(id);
    }
}
