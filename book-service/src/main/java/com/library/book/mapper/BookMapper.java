package com.library.book.mapper;

import com.library.book.dto.BookRequestDTO;
import com.library.book.dto.BookResponseDTO;
import com.library.book.entity.Book;
import org.springframework.stereotype.Component;

/** Conversion Entité <-> DTO : l'entité JPA ne sort jamais de la couche métier. */
@Component
public class BookMapper {

    public Book toEntity(BookRequestDTO dto) {
        return Book.builder()
                .isbn(dto.isbn())
                .title(dto.title())
                .author(dto.author())
                .category(dto.category())
                .publicationYear(dto.publicationYear())
                .language(dto.language() != null ? dto.language() : "FR")
                .totalCopies(dto.totalCopies())
                .availableCopies(dto.totalCopies())
                .build();
    }

    public void updateEntity(Book book, BookRequestDTO dto) {
        book.setIsbn(dto.isbn());
        book.setTitle(dto.title());
        book.setAuthor(dto.author());
        book.setCategory(dto.category());
        book.setPublicationYear(dto.publicationYear());
        if (dto.language() != null) {
            book.setLanguage(dto.language());
        }
    }

    public BookResponseDTO toDto(Book book) {
        return new BookResponseDTO(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getPublicationYear(),
                book.getLanguage(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getAvailableCopies() > 0);
    }
}
