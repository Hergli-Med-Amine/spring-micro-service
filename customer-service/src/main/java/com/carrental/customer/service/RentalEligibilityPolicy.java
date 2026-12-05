package com.carrental.customer.service;

import com.carrental.customer.entity.Customer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;

/** Règle métier : un client peut louer s'il a l'âge minimum, assez d'ancienneté de permis et n'est pas blacklisté. */
@Component
public class RentalEligibilityPolicy {

    private final int minAge;
    private final int minLicenseYears;

    public RentalEligibilityPolicy(@Value("${rental.min-age:21}") int minAge,
                                   @Value("${rental.min-license-years:2}") int minLicenseYears) {
        this.minAge = minAge;
        this.minLicenseYears = minLicenseYears;
    }

    public int age(Customer c) {
        return Period.between(c.getBirthDate(), LocalDate.now()).getYears();
    }

    public int licenseYears(Customer c) {
        return Period.between(c.getLicenseIssueDate(), LocalDate.now()).getYears();
    }

    public boolean isEligible(Customer c) {
        return !c.isBlacklisted() && age(c) >= minAge && licenseYears(c) >= minLicenseYears;
    }
}
