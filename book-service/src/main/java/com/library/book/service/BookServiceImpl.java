package com.library.book.service;

import com.library.book.dto.BookRequestDTO;
import com.library.book.dto.BookResponseDTO;
import com.library.book.entity.Book;
import com.library.book.entity.Category;
import com.library.book.exception.BusinessException;
import com.library.book.exception.ResourceNotFoundException;
import com.library.book.mapper.BookMapper;
import com.library.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> findAll(String keyword, Category category) {
        List<Book> books;
        if (category != null) {
            books = bookRepository.findByCategory(category);
        } else if (keyword != null && !keyword.isBlank()) {
            books = bookRepository.findByTitleContainingIgnoreCase(keyword);
        } else {
            books = bookRepository.findAll();
        }
        return books.stream().map(bookMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDTO findById(Long id) {
        return bookMapper.toDto(getBook(id));
    }

    @Override
    public BookResponseDTO create(BookRequestDTO request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new BusinessException("Un livre avec l'ISBN " + request.isbn() + " existe déjà");
        }
        return bookMapper.toDto(bookRepository.save(bookMapper.toEntity(request)));
    }

    @Override
    public BookResponseDTO update(Long id, BookRequestDTO request) {
        Book book = getBook(id);
        int borrowed = book.getTotalCopies() - book.getAvailableCopies();
        if (request.totalCopies() < borrowed) {
            throw new BusinessException("Impossible : " + borrowed + " exemplaire(s) actuellement emprunté(s)");
        }
        bookMapper.updateEntity(book, request);
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.totalCopies() - borrowed);
        return bookMapper.toDto(book);
    }

    @Override
    public void delete(Long id) {
        Book book = getBook(id);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new BusinessException("Impossible de supprimer un livre ayant des exemplaires empruntés");
        }
        bookRepository.delete(book);
    }

    @Override
    public BookResponseDTO borrowCopy(Long id) {
        Book book = getBook(id);
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("Aucun exemplaire disponible pour le livre " + id);
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return bookMapper.toDto(book);
    }

    @Override
    public BookResponseDTO returnCopy(Long id) {
        Book book = getBook(id);
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new BusinessException("Tous les exemplaires du livre " + id + " sont déjà en stock");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return bookMapper.toDto(book);
    }

    private Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livre introuvable : " + id));
    }
}
