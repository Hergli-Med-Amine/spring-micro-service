package com.carrental.rental.repository;

import com.carrental.rental.entity.Rental;
import com.carrental.rental.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByCustomerIdOrderByStartDateDesc(Long customerId);
    List<Rental> findByCarIdOrderByStartDateDesc(Long carId);
    List<Rental> findByStatus(RentalStatus status);
    long countByCustomerIdAndStatus(Long customerId, RentalStatus status);
}
