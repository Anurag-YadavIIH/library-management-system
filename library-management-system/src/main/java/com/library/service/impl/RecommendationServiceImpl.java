package com.library.service.impl;

import com.library.exception.EntityNotFoundException;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.recommendation.RecommendationStrategy;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.PatronRepository;
import com.library.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RecommendationServiceImpl implements RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationServiceImpl.class);

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;

    public RecommendationServiceImpl(LoanRepository loanRepository,
                                     BookRepository bookRepository,
                                     PatronRepository patronRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
    }

    @Override
    public List<Book> recommend(String patronId, RecommendationStrategy strategy, int limit) {
        if (!patronRepository.existsById(patronId)) {
            throw new EntityNotFoundException("No patron with id " + patronId);
        }
        List<Book> borrowed = borrowedBooks(patronId);
        List<Book> catalogue = bookRepository.findAll();
        List<Book> recs = strategy.recommend(borrowed, catalogue, limit);
        log.info("Generated {} recommendation(s) for patron {} using {}",
                recs.size(), patronId, strategy.getClass().getSimpleName());
        return recs;
    }

    /** Distinct books the patron has borrowed (most-recent order preserved). */
    private List<Book> borrowedBooks(String patronId) {
        Set<String> isbns = new LinkedHashSet<>();
        for (Loan loan : loanRepository.findByPatron(patronId)) {
            isbns.add(loan.getIsbn());
        }
        List<Book> books = new ArrayList<>();
        for (String isbn : isbns) {
            bookRepository.findById(isbn).ifPresent(books::add);
        }
        return books;
    }
}
