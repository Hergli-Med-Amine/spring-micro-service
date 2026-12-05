package com.carrental.car.entity;

/** Cycle de vie d'un véhicule dans le parc de l'agence. */
public enum CarStatus {
    AVAILABLE,      // disponible à la location
    RENTED,         // actuellement loué
    MAINTENANCE     // en entretien / réparation
}
