package com.carrental.car.web;

import com.carrental.car.dto.CarRequestDTO;
import com.carrental.car.dto.CarResponseDTO;
import com.carrental.car.dto.ReturnCarDTO;
import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.CarStatus;
import com.carrental.car.service.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Couche présentation : ne manipule que des DTO, jamais l'entité Car. */
@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping
    public List<CarResponseDTO> search(@RequestParam(required = false) String brand,
                                       @RequestParam(required = false) CarCategory category,
                                       @RequestParam(required = false) CarStatus status) {
        return carService.search(brand, category, status);
    }

    @GetMapping("/{id}")
    public CarResponseDTO findById(@PathVariable Long id) {
        return carService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO create(@Valid @RequestBody CarRequestDTO request) {
        return carService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO update(@PathVariable Long id, @Valid @RequestBody CarRequestDTO request) {
        return carService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        carService.delete(id);
    }

    @PatchMapping("/{id}/maintenance")
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO sendToMaintenance(@PathVariable Long id) {
        return carService.sendToMaintenance(id);
    }

    @PatchMapping("/{id}/maintenance/end")
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO endMaintenance(@PathVariable Long id) {
        return carService.endMaintenance(id);
    }

    /** Appelé de manière synchrone par rental-service au départ d'une location. */
    @PutMapping("/{id}/reserve")
    public CarResponseDTO reserve(@PathVariable Long id) {
        return carService.reserve(id);
    }

    /** Appelé de manière synchrone par rental-service au retour du véhicule. */
    @PutMapping("/{id}/release")
    public CarResponseDTO release(@PathVariable Long id, @Valid @RequestBody ReturnCarDTO body) {
        return carService.release(id, body.mileage());
    }
}
