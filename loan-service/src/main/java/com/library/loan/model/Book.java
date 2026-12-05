package com.library.loan.model;

/** Représentation locale d'un livre renvoyé par book-service (non persistée). */
public record Book(Long id, String isbn, String title, String author, int availableCopies, boolean available) {
}
