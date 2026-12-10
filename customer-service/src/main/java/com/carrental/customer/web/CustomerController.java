package com.carrental.customer.web;

import com.carrental.customer.dto.CustomerRequestDTO;
import com.carrental.customer.dto.CustomerResponseDTO;
import com.carrental.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Clients", description = "Clients de l'agence et éligibilité à la location")
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "Lister les clients (filtre par nom)")
    @GetMapping
    public List<CustomerResponseDTO> findAll(@RequestParam(required = false) String lastName) {
        return customerService.findAll(lastName);
    }

    @Operation(summary = "Détail d'un client")
    @GetMapping("/{id}")
    public CustomerResponseDTO findById(@PathVariable Long id) {
        return customerService.findById(id);
    }

    @Operation(summary = "Ajouter un client (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO create(@Valid @RequestBody CustomerRequestDTO request) {
        return customerService.create(request);
    }

    @Operation(summary = "Modifier un client (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO update(@PathVariable Long id, @Valid @RequestBody CustomerRequestDTO request) {
        return customerService.update(id, request);
    }

    @Operation(summary = "Mettre sur liste noire (ADMIN)")
    @PatchMapping("/{id}/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO blacklist(@PathVariable Long id) {
        return customerService.setBlacklisted(id, true);
    }

    @Operation(summary = "Retirer de la liste noire (ADMIN)")
    @PatchMapping("/{id}/whitelist")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponseDTO whitelist(@PathVariable Long id) {
        return customerService.setBlacklisted(id, false);
    }

    @Operation(summary = "Supprimer un client (ADMIN)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        customerService.delete(id);
    }
}
