package com.carrental.customer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "customers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /** Numéro de carte d'identité ou de passeport */
    @Column(name = "id_card_number", nullable = false, unique = true, length = 20)
    private String idCardNumber;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "license_number", nullable = false, unique = true, length = 30)
    private String licenseNumber;

    /** Date d'obtention du permis de conduire */
    @Column(name = "license_issue_date", nullable = false)
    private LocalDate licenseIssueDate;

    /** Client mis sur liste noire (incident, impayé...) */
    @Column(nullable = false)
    private boolean blacklisted;
}
