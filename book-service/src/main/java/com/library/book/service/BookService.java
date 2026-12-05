package com.library.book.service;

import com.library.book.dto.BookRequestDTO;
import com.library.book.dto.BookResponseDTO;
import com.library.book.entity.Category;

import java.util.List;

public interface BookService {
    List<BookResponseDTO> findAll(String keyword, Category category);
    BookResponseDTO findById(Long id);
    BookResponseDTO create(BookRequestDTO request);
    BookResponseDTO update(Long id, BookRequestDTO request);
    void delete(Long id);
    BookResponseDTO borrowCopy(Long id);
    BookResponseDTO returnCopy(Long id);
}
