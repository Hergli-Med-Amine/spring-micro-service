package com.carrental.car.web;

import com.carrental.car.dto.CarRequestDTO;
import com.carrental.car.dto.CarResponseDTO;
import com.carrental.car.dto.ReturnCarDTO;
import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.CarStatus;
import com.carrental.car.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Couche présentation : ne manipule que des DTO, jamais l'entité Car. */
@Tag(name = "Véhicules", description = "Parc automobile de l'agence")
@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @Operation(summary = "Rechercher des véhicules (marque, catégorie, statut)")
    @GetMapping
    public List<CarResponseDTO> search(@RequestParam(required = false) String brand,
                                       @RequestParam(required = false) CarCategory category,
                                       @RequestParam(required = false) CarStatus status) {
        return carService.search(brand, category, status);
    }

    @Operation(summary = "Détail d'un véhicule")
    @GetMapping("/{id}")
    public CarResponseDTO findById(@PathVariable Long id) {
        return carService.findById(id);
    }

    @Operation(summary = "Ajouter un véhicule (ADMIN)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO create(@Valid @RequestBody CarRequestDTO request) {
        return carService.create(request);
    }

    @Operation(summary = "Modifier un véhicule (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO update(@PathVariable Long id, @Valid @RequestBody CarRequestDTO request) {
        return carService.update(id, request);
    }

    @Operation(summary = "Supprimer un véhicule (ADMIN)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        carService.delete(id);
    }

    @Operation(summary = "Envoyer en entretien (ADMIN)")
    @PatchMapping("/{id}/maintenance")
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO sendToMaintenance(@PathVariable Long id) {
        return carService.sendToMaintenance(id);
    }

    @Operation(summary = "Fin d'entretien (ADMIN)")
    @PatchMapping("/{id}/maintenance/end")
    @PreAuthorize("hasRole('ADMIN')")
    public CarResponseDTO endMaintenance(@PathVariable Long id) {
        return carService.endMaintenance(id);
    }

    /** Appelé de manière synchrone par rental-service au départ d'une location. */
    @Operation(summary = "Réserver le véhicule (appelé par rental-service)")
    @PutMapping("/{id}/reserve")
    public CarResponseDTO reserve(@PathVariable Long id) {
        return carService.reserve(id);
    }

    /** Appelé de manière synchrone par rental-service au retour du véhicule. */
    @Operation(summary = "Libérer le véhicule et mettre à jour le kilométrage (appelé par rental-service)")
    @PutMapping("/{id}/release")
    public CarResponseDTO release(@PathVariable Long id, @Valid @RequestBody ReturnCarDTO body) {
        return carService.release(id, body.mileage());
    }
}
