package com.carrental.rental.web;

import com.carrental.rental.dto.RentalRequestDTO;
import com.carrental.rental.dto.RentalResponseDTO;
import com.carrental.rental.dto.ReturnRequestDTO;
import com.carrental.rental.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Locations", description = "Contrats de location")
@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @Operation(summary = "Toutes les locations (ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<RentalResponseDTO> findAll() {
        return rentalService.findAll();
    }

    @Operation(summary = "Détail d'une location")
    @GetMapping("/{id}")
    public RentalResponseDTO findById(@PathVariable Long id) {
        return rentalService.findById(id);
    }

    @Operation(summary = "Locations d'un client")
    @GetMapping("/customer/{customerId}")
    public List<RentalResponseDTO> findByCustomer(@PathVariable Long customerId) {
        return rentalService.findByCustomer(customerId);
    }

    @Operation(summary = "Historique d'un véhicule (ADMIN)")
    @GetMapping("/car/{carId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RentalResponseDTO> findByCar(@PathVariable Long carId) {
        return rentalService.findByCar(carId);
    }

    @Operation(summary = "Louer un véhicule (appels synchrones customer-service + car-service)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponseDTO rent(@Valid @RequestBody RentalRequestDTO request) {
        return rentalService.rent(request);
    }

    @Operation(summary = "Retour du véhicule avec relevé du compteur")
    @PutMapping("/{id}/return")
    public RentalResponseDTO returnCar(@PathVariable Long id, @Valid @RequestBody ReturnRequestDTO body) {
        return rentalService.returnCar(id, body.mileage());
    }
}
