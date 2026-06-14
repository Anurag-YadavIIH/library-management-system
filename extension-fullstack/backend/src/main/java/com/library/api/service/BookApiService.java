package com.library.api.service;

import com.library.api.dto.*;
import com.library.api.entity.BookEntity;
import com.library.api.exception.ConflictException;
import com.library.api.exception.NotFoundException;
import com.library.api.mapper.LibraryMapper;
import com.library.api.repository.BookJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookApiService {

    private static final Logger log = LoggerFactory.getLogger(BookApiService.class);

    private final BookJpaRepository repository;

    public BookApiService(BookJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BookResponse addBook(BookRequest req) {
        if (repository.existsById(req.isbn())) {
            throw new ConflictException("Book with ISBN " + req.isbn() + " already exists");
        }
        BookEntity entity = new BookEntity(req.isbn(), req.title(), req.author(),
                req.publicationYear(), req.genre(), req.totalCopies());
        repository.save(entity);
        log.info("Added book '{}' (ISBN {}) with {} copies", req.title(), req.isbn(), req.totalCopies());
        return LibraryMapper.toBookResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAll() {
        return repository.findAll().stream().map(LibraryMapper::toBookResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getByIsbn(String isbn) {
        return LibraryMapper.toBookResponse(find(isbn));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> search(String query) {
        if (query == null || query.isBlank()) {
            return getAll();
        }
        log.debug("Searching books for '{}'", query);
        return repository.search(query.trim()).stream().map(LibraryMapper::toBookResponse).toList();
    }

    @Transactional
    public BookResponse updateBook(String isbn, BookUpdateRequest req) {
        BookEntity book = find(isbn);
        if (req.title() != null) book.setTitle(req.title());
        if (req.author() != null) book.setAuthor(req.author());
        if (req.publicationYear() != null) book.setPublicationYear(req.publicationYear());
        if (req.genre() != null) book.setGenre(req.genre());
        if (req.totalCopies() != null) {
            int borrowed = book.getTotalCopies() - book.getAvailableCopies();
            if (req.totalCopies() < borrowed) {
                throw new ConflictException("Cannot set total copies below "
                        + borrowed + " (currently borrowed)");
            }
            book.setAvailableCopies(req.totalCopies() - borrowed);
            book.setTotalCopies(req.totalCopies());
        }
        log.info("Updated book {}", isbn);
        return LibraryMapper.toBookResponse(book);
    }

    @Transactional
    public void deleteBook(String isbn) {
        BookEntity book = find(isbn);
        if (book.getAvailableCopies() != book.getTotalCopies()) {
            throw new ConflictException("Cannot remove book with copies still on loan");
        }
        repository.delete(book);
        log.info("Removed book {}", isbn);
    }

    private BookEntity find(String isbn) {
        return repository.findById(isbn)
                .orElseThrow(() -> new NotFoundException("No book with ISBN " + isbn));
    }
}
