package com.library.book.repository;

import com.library.book.entity.Book;
import com.library.book.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);
    List<Book> findByCategory(Category category);
    List<Book> findByTitleContainingIgnoreCase(String keyword);
}
