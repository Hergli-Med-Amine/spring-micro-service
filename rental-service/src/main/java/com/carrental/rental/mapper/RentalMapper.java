package com.carrental.rental.mapper;

import com.carrental.rental.dto.RentalResponseDTO;
import com.carrental.rental.entity.Rental;
import com.carrental.rental.entity.RentalStatus;
import com.carrental.rental.model.Car;
import com.carrental.rental.model.Customer;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class RentalMapper {

    private final Clock clock;

    public RentalMapper(Clock clock) {
        this.clock = clock;
    }

    public RentalResponseDTO toDto(Rental r, Car car, Customer customer) {
        LocalDate reference = r.getStatus() == RentalStatus.COMPLETED ? r.getReturnDate() : LocalDate.now(clock);
        boolean late = reference.isAfter(r.getPlannedEndDate());
        Integer distance = r.getEndMileage() != null ? r.getEndMileage() - r.getStartMileage() : null;
        return new RentalResponseDTO(
                r.getId(),
                r.getCarId(),
                car != null ? car.label() : null,
                car != null ? car.registrationNumber() : null,
                r.getCustomerId(),
                customer != null ? customer.fullName() : null,
                r.getStartDate(),
                r.getPlannedEndDate(),
                r.getReturnDate(),
                r.getDailyPrice(),
                distance,
                r.getEstimatedPrice(),
                r.getFinalPrice(),
                r.getStatus(),
                late);
    }
}
