package com.library.book.dto;

import com.library.book.entity.Category;
import jakarta.validation.constraints.*;

/** DTO d'entrée : ce que le client envoie (pas d'id, pas de nombre d'exemplaires disponibles). */
public record BookRequestDTO(
        @NotBlank @Size(max = 20) String isbn,
        @NotBlank String title,
        @NotBlank String author,
        @NotNull Category category,
        @Min(0) @Max(2100) Integer publicationYear,
        @Size(max = 30) String language,
        @Min(1) int totalCopies) {
}
