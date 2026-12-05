package com.carrental.car.service;

import com.carrental.car.dto.CarRequestDTO;
import com.carrental.car.dto.CarResponseDTO;
import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.CarStatus;

import java.util.List;

public interface CarService {
    List<CarResponseDTO> search(String brand, CarCategory category, CarStatus status);
    CarResponseDTO findById(Long id);
    CarResponseDTO create(CarRequestDTO request);
    CarResponseDTO update(Long id, CarRequestDTO request);
    void delete(Long id);
    CarResponseDTO reserve(Long id);
    CarResponseDTO release(Long id, int newMileage);
    CarResponseDTO sendToMaintenance(Long id);
    CarResponseDTO endMaintenance(Long id);
}
