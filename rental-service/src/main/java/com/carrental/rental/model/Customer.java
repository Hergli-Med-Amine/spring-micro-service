package com.carrental.rental.model;

/** Vue locale d'un client renvoyé par customer-service (non persistée). */
public record Customer(Long id, String fullName, String email, int age, int licenseYears,
                       boolean blacklisted, boolean eligibleToRent) {
}
