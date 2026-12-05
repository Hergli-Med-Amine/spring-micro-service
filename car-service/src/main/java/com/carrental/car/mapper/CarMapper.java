package com.carrental.car.mapper;

import com.carrental.car.dto.CarRequestDTO;
import com.carrental.car.dto.CarResponseDTO;
import com.carrental.car.entity.Car;
import com.carrental.car.entity.CarStatus;
import org.springframework.stereotype.Component;

/** Conversion Entité <-> DTO : l'entité JPA ne sort jamais de la couche métier. */
@Component
public class CarMapper {

    public Car toEntity(CarRequestDTO dto) {
        Car car = new Car();
        updateEntity(car, dto);
        car.setMileage(dto.mileage());
        car.setStatus(CarStatus.AVAILABLE);
        return car;
    }

    public void updateEntity(Car car, CarRequestDTO dto) {
        car.setRegistrationNumber(dto.registrationNumber().toUpperCase());
        car.setBrand(dto.brand());
        car.setModel(dto.model());
        car.setManufactureYear(dto.manufactureYear());
        car.setFuelType(dto.fuelType());
        car.setGearbox(dto.gearbox());
        car.setCategory(dto.category());
        car.setSeats(dto.seats());
        car.setDailyPrice(dto.dailyPrice());
    }

    public CarResponseDTO toDto(Car car) {
        return new CarResponseDTO(
                car.getId(),
                car.getRegistrationNumber(),
                car.getBrand(),
                car.getModel(),
                car.getBrand() + " " + car.getModel() + " (" + car.getManufactureYear() + ")",
                car.getManufactureYear(),
                car.getFuelType(),
                car.getGearbox(),
                car.getCategory(),
                car.getSeats(),
                car.getMileage(),
                car.getDailyPrice(),
                car.getStatus(),
                car.getStatus() == CarStatus.AVAILABLE);
    }
}
