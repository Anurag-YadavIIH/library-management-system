package com.library.service.impl;

import com.library.exception.DuplicateEntityException;
import com.library.exception.EntityNotFoundException;
import com.library.exception.InvalidOperationException;
import com.library.factory.SearchStrategyFactory;
import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.enums.CopyStatus;
import com.library.model.enums.SearchType;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.service.BookService;
import com.library.util.IdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class BookServiceImpl implements BookService {

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final SearchStrategyFactory searchFactory;
    private final IdGenerator copyIds = new IdGenerator("COPY");

    public BookServiceImpl(BookRepository bookRepository,
                           BookCopyRepository copyRepository,
                           SearchStrategyFactory searchFactory) {
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.searchFactory = searchFactory;
    }

    @Override
    public Book addBook(String isbn, String title, String author, int year, String genre) {
        if (bookRepository.existsById(isbn)) {
            throw new DuplicateEntityException("Book already exists with ISBN " + isbn);
        }
        Book book = bookRepository.save(new Book(isbn, title, author, year, genre));
        log.info("Added book {}", book);
        return book;
    }

    @Override
    public List<BookCopy> addCopies(String isbn, String branchId, int count) {
        requireBook(isbn);
        if (count <= 0) throw new IllegalArgumentException("count must be positive");
        List<BookCopy> created = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BookCopy copy = copyRepository.save(new BookCopy(copyIds.next(), isbn, branchId));
            created.add(copy);
        }
        log.info("Added {} copies of ISBN {} to branch {}", count, isbn, branchId);
        return created;
    }

    @Override
    public Book updateBook(String isbn, String title, String author, int year, String genre) {
        Book book = requireBook(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublicationYear(year);
        book.setGenre(genre);
        bookRepository.save(book);
        log.info("Updated book {}", book);
        return book;
    }

    @Override
    public void removeBook(String isbn) {
        requireBook(isbn);
        boolean anyOnLoan = copyRepository.findByIsbn(isbn).stream()
                .anyMatch(c -> c.getStatus() == CopyStatus.BORROWED);
        if (anyOnLoan) {
            throw new InvalidOperationException(
                    "Cannot remove ISBN " + isbn + ": one or more copies are on loan");
        }
        copyRepository.findByIsbn(isbn).forEach(c -> copyRepository.deleteById(c.getCopyId()));
        bookRepository.deleteById(isbn);
        log.info("Removed book and all copies for ISBN {}", isbn);
    }

    @Override
    public Book getBook(String isbn) {
        return requireBook(isbn);
    }

    @Override
    public List<Book> listBooks() {
        return bookRepository.findAll();
    }

    @Override
    public List<Book> search(SearchType type, String query) {
        List<Book> results = searchFactory.create(type).search(bookRepository.findAll(), query);
        log.info("Search [{}='{}'] returned {} result(s)", type, query, results.size());
        return results;
    }

    @Override
    public long totalCopies(String isbn) {
        return copyRepository.findByIsbn(isbn).size();
    }

    @Override
    public long availableCopies(String isbn) {
        return copyRepository.findByIsbn(isbn).stream()
                .filter(c -> c.getStatus() == CopyStatus.AVAILABLE)
                .count();
    }

    private Book requireBook(String isbn) {
        return bookRepository.findById(isbn)
                .orElseThrow(() -> new EntityNotFoundException("No book with ISBN " + isbn));
    }
}
