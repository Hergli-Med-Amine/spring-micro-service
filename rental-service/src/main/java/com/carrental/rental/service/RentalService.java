package com.carrental.rental.service;

import com.carrental.rental.dto.RentalRequestDTO;
import com.carrental.rental.dto.RentalResponseDTO;

import java.util.List;

public interface RentalService {
    List<RentalResponseDTO> findAll();
    RentalResponseDTO findById(Long id);
    List<RentalResponseDTO> findByCustomer(Long customerId);
    List<RentalResponseDTO> findByCar(Long carId);
    RentalResponseDTO rent(RentalRequestDTO request);
    RentalResponseDTO returnCar(Long rentalId, int mileage);
}
