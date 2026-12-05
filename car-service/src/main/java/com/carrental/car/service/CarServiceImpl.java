package com.carrental.car.service;

import com.carrental.car.dto.CarRequestDTO;
import com.carrental.car.dto.CarResponseDTO;
import com.carrental.car.entity.Car;
import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.CarStatus;
import com.carrental.car.exception.BusinessException;
import com.carrental.car.exception.ResourceNotFoundException;
import com.carrental.car.mapper.CarMapper;
import com.carrental.car.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final CarMapper carMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CarResponseDTO> search(String brand, CarCategory category, CarStatus status) {
        String b = (brand == null || brand.isBlank()) ? null : brand;
        return carRepository.search(b, category, status).stream().map(carMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CarResponseDTO findById(Long id) {
        return carMapper.toDto(getCar(id));
    }

    @Override
    public CarResponseDTO create(CarRequestDTO request) {
        if (carRepository.existsByRegistrationNumber(request.registrationNumber().toUpperCase())) {
            throw new BusinessException("Immatriculation déjà enregistrée : " + request.registrationNumber());
        }
        return carMapper.toDto(carRepository.save(carMapper.toEntity(request)));
    }

    @Override
    public CarResponseDTO update(Long id, CarRequestDTO request) {
        Car car = getCar(id);
        if (carRepository.existsByRegistrationNumberAndIdNot(request.registrationNumber().toUpperCase(), id)) {
            throw new BusinessException("Immatriculation déjà enregistrée : " + request.registrationNumber());
        }
        if (request.mileage() < car.getMileage()) {
            throw new BusinessException("Le kilométrage ne peut pas diminuer (" + car.getMileage() + " km)");
        }
        carMapper.updateEntity(car, request);
        car.setMileage(request.mileage());
        return carMapper.toDto(car);
    }

    @Override
    public void delete(Long id) {
        Car car = getCar(id);
        if (car.getStatus() == CarStatus.RENTED) {
            throw new BusinessException("Impossible de supprimer un véhicule en cours de location");
        }
        carRepository.delete(car);
    }

    @Override
    public CarResponseDTO reserve(Long id) {
        Car car = getCar(id);
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessException("Le véhicule " + car.getRegistrationNumber()
                    + " n'est pas disponible (statut : " + car.getStatus() + ")");
        }
        car.setStatus(CarStatus.RENTED);
        return carMapper.toDto(car);
    }

    @Override
    public CarResponseDTO release(Long id, int newMileage) {
        Car car = getCar(id);
        if (car.getStatus() != CarStatus.RENTED) {
            throw new BusinessException("Le véhicule " + car.getRegistrationNumber() + " n'est pas en location");
        }
        if (newMileage < car.getMileage()) {
            throw new BusinessException("Kilométrage de retour (" + newMileage
                    + ") inférieur au kilométrage de départ (" + car.getMileage() + ")");
        }
        car.setMileage(newMileage);
        car.setStatus(CarStatus.AVAILABLE);
        return carMapper.toDto(car);
    }

    @Override
    public CarResponseDTO sendToMaintenance(Long id) {
        Car car = getCar(id);
        if (car.getStatus() == CarStatus.RENTED) {
            throw new BusinessException("Le véhicule est en location, il ne peut pas partir en entretien");
        }
        car.setStatus(CarStatus.MAINTENANCE);
        return carMapper.toDto(car);
    }

    @Override
    public CarResponseDTO endMaintenance(Long id) {
        Car car = getCar(id);
        if (car.getStatus() != CarStatus.MAINTENANCE) {
            throw new BusinessException("Le véhicule n'est pas en entretien");
        }
        car.setStatus(CarStatus.AVAILABLE);
        return carMapper.toDto(car);
    }

    private Car getCar(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + id));
    }
}
