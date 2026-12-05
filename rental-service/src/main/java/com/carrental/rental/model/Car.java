package com.carrental.rental.model;

import java.math.BigDecimal;

/** Vue locale d'un véhicule renvoyé par car-service (non persistée). */
public record Car(Long id, String registrationNumber, String label, int mileage,
                  BigDecimal dailyPrice, String status, boolean available) {
}
