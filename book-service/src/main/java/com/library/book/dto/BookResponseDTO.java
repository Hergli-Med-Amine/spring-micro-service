package com.library.book.dto;

import com.library.book.entity.Category;

/** DTO de sortie : ce que la couche présentation expose. */
public record BookResponseDTO(
        Long id,
        String isbn,
        String title,
        String author,
        Category category,
        Integer publicationYear,
        String language,
        int totalCopies,
        int availableCopies,
        boolean available) {
}
