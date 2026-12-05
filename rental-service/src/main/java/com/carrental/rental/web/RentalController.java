package com.carrental.rental.web;

import com.carrental.rental.dto.RentalRequestDTO;
import com.carrental.rental.dto.RentalResponseDTO;
import com.carrental.rental.dto.ReturnRequestDTO;
import com.carrental.rental.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<RentalResponseDTO> findAll() {
        return rentalService.findAll();
    }

    @GetMapping("/{id}")
    public RentalResponseDTO findById(@PathVariable Long id) {
        return rentalService.findById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<RentalResponseDTO> findByCustomer(@PathVariable Long customerId) {
        return rentalService.findByCustomer(customerId);
    }

    @GetMapping("/car/{carId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RentalResponseDTO> findByCar(@PathVariable Long carId) {
        return rentalService.findByCar(carId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponseDTO rent(@Valid @RequestBody RentalRequestDTO request) {
        return rentalService.rent(request);
    }

    @PutMapping("/{id}/return")
    public RentalResponseDTO returnCar(@PathVariable Long id, @Valid @RequestBody ReturnRequestDTO body) {
        return rentalService.returnCar(id, body.mileage());
    }
}
