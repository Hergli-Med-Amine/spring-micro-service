package com.carrental.car.repository;

import com.carrental.car.entity.Car;
import com.carrental.car.entity.CarCategory;
import com.carrental.car.entity.CarStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumberAndIdNot(String registrationNumber, Long id);

    /** Recherche multi-critères : chaque filtre null est ignoré. */
    @Query("""
            SELECT c FROM Car c
            WHERE (:brand IS NULL OR LOWER(c.brand) = LOWER(:brand))
              AND (:category IS NULL OR c.category = :category)
              AND (:status IS NULL OR c.status = :status)
            ORDER BY c.brand, c.model
            """)
    List<Car> search(@Param("brand") String brand,
                     @Param("category") CarCategory category,
                     @Param("status") CarStatus status);
}
