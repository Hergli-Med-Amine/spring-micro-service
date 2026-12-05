package com.library.loan.model;

/** Représentation locale d'un adhérent renvoyé par member-service (non persistée). */
public record Member(Long id, String fullName, String email, int maxLoans, boolean active) {
}
