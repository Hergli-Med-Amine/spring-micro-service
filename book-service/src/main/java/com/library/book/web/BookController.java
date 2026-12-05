package com.library.book.web;

import com.library.book.dto.BookRequestDTO;
import com.library.book.dto.BookResponseDTO;
import com.library.book.entity.Category;
import com.library.book.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Couche présentation : ne manipule que des DTO, jamais l'entité Book. */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public List<BookResponseDTO> findAll(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) Category category) {
        return bookService.findAll(keyword, category);
    }

    @GetMapping("/{id}")
    public BookResponseDTO findById(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponseDTO create(@Valid @RequestBody BookRequestDTO request) {
        return bookService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponseDTO update(@PathVariable Long id, @Valid @RequestBody BookRequestDTO request) {
        return bookService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    /** Appelé de manière synchrone par loan-service lors d'un emprunt. */
    @PutMapping("/{id}/borrow")
    public BookResponseDTO borrow(@PathVariable Long id) {
        return bookService.borrowCopy(id);
    }

    /** Appelé de manière synchrone par loan-service lors d'un retour. */
    @PutMapping("/{id}/return")
    public BookResponseDTO giveBack(@PathVariable Long id) {
        return bookService.returnCopy(id);
    }
}
