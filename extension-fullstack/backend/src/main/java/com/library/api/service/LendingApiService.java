package com.library.api.service;

import com.library.api.dto.LoanResponse;
import com.library.api.entity.BookEntity;
import com.library.api.entity.LoanEntity;
import com.library.api.entity.PatronEntity;
import com.library.api.exception.BadRequestException;
import com.library.api.exception.NotFoundException;
import com.library.api.mapper.LibraryMapper;
import com.library.api.repository.BookJpaRepository;
import com.library.api.repository.LoanJpaRepository;
import com.library.api.repository.PatronJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class LendingApiService {

    private static final Logger log = LoggerFactory.getLogger(LendingApiService.class);
    private static final int LOAN_PERIOD_DAYS = 14;

    private final BookJpaRepository books;
    private final PatronJpaRepository patrons;
    private final LoanJpaRepository loans;

    public LendingApiService(BookJpaRepository books, PatronJpaRepository patrons, LoanJpaRepository loans) {
        this.books = books;
        this.patrons = patrons;
        this.loans = loans;
    }

    @Transactional
    public LoanResponse checkout(String isbn, String patronId) {
        BookEntity book = books.findById(isbn)
                .orElseThrow(() -> new NotFoundException("No book with ISBN " + isbn));
        PatronEntity patron = patrons.findById(patronId)
                .orElseThrow(() -> new NotFoundException("No patron with id " + patronId));

        if (book.getAvailableCopies() <= 0) {
            throw new BadRequestException("No copies of '" + book.getTitle() + "' are available");
        }
        loans.findByIsbnAndPatronIdAndReturnDateIsNull(isbn, patronId).ifPresent(l -> {
            throw new BadRequestException("Patron already has an active loan for this book");
        });

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        LocalDate now = LocalDate.now();
        LoanEntity loan = new LoanEntity("LOAN-" + UUID.randomUUID().toString().substring(0, 8),
                isbn, patronId, now, now.plusDays(LOAN_PERIOD_DAYS));
        loans.save(loan);
        log.info("Checked out '{}' to {} (due {})", book.getTitle(), patron.getName(), loan.getDueDate());
        return LibraryMapper.toLoanResponse(loan, book.getTitle(), patron.getName());
    }

    @Transactional
    public LoanResponse returnBook(String loanId) {
        LoanEntity loan = loans.findById(loanId)
                .orElseThrow(() -> new NotFoundException("No loan with id " + loanId));
        if (!loan.isActive()) {
            throw new BadRequestException("Loan " + loanId + " has already been returned");
        }
        loan.setReturnDate(LocalDate.now());
        BookEntity book = books.findById(loan.getIsbn()).orElse(null);
        String title = loan.getIsbn();
        if (book != null) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            title = book.getTitle();
        }
        PatronEntity patron = patrons.findById(loan.getPatronId()).orElse(null);
        String patronName = patron != null ? patron.getName() : loan.getPatronId();
        log.info("Returned '{}' from {}", title, patronName);
        return LibraryMapper.toLoanResponse(loan, title, patronName);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getAllLoans() {
        return loans.findAll().stream().map(this::enrich).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> getHistoryForPatron(String patronId) {
        if (!patrons.existsById(patronId)) {
            throw new NotFoundException("No patron with id " + patronId);
        }
        return loans.findByPatronId(patronId).stream().map(this::enrich).toList();
    }

    private LoanResponse enrich(LoanEntity loan) {
        String title = books.findById(loan.getIsbn()).map(BookEntity::getTitle).orElse(loan.getIsbn());
        String patronName = patrons.findById(loan.getPatronId())
                .map(PatronEntity::getName).orElse(loan.getPatronId());
        return LibraryMapper.toLoanResponse(loan, title, patronName);
    }
}
