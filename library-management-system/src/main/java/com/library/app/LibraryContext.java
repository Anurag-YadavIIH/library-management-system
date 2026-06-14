package com.library.app;

import com.library.factory.RecommendationStrategyFactory;
import com.library.factory.SearchStrategyFactory;
import com.library.observer.EmailNotificationObserver;
import com.library.observer.SmsNotificationObserver;
import com.library.repository.*;
import com.library.repository.impl.*;
import com.library.service.*;
import com.library.service.impl.*;

/**
 * Composition root: the single place where concrete implementations are wired
 * to their interfaces. Everything above this layer depends only on abstractions
 * (Dependency-Inversion Principle). Swapping the in-memory repositories for a
 * JDBC/JPA-backed set would only require changes here.
 */
public class LibraryContext {

    // Repositories (interfaces, concrete impls chosen here)
    private final BookRepository bookRepository = new InMemoryBookRepository();
    private final BookCopyRepository copyRepository = new InMemoryBookCopyRepository();
    private final PatronRepository patronRepository = new InMemoryPatronRepository();
    private final BranchRepository branchRepository = new InMemoryBranchRepository();
    private final LoanRepository loanRepository = new InMemoryLoanRepository();
    private final ReservationRepository reservationRepository = new InMemoryReservationRepository();

    // Factories
    private final SearchStrategyFactory searchStrategyFactory = new SearchStrategyFactory();
    private final RecommendationStrategyFactory recommendationStrategyFactory =
            new RecommendationStrategyFactory();

    // Services
    private final ReservationService reservationService = new ReservationServiceImpl(
            reservationRepository, bookRepository, copyRepository, patronRepository);

    private final BookService bookService = new BookServiceImpl(
            bookRepository, copyRepository, searchStrategyFactory);

    private final PatronService patronService = new PatronServiceImpl(
            patronRepository, loanRepository);

    private final LendingService lendingService = new LendingServiceImpl(
            copyRepository, loanRepository, patronRepository, reservationService);

    private final BranchService branchService = new BranchServiceImpl(
            branchRepository, copyRepository);

    private final RecommendationService recommendationService = new RecommendationServiceImpl(
            loanRepository, bookRepository, patronRepository);

    public LibraryContext() {
        // Register notification channels with the reservation subject (Observer pattern).
        reservationService.subscribe(new EmailNotificationObserver());
        reservationService.subscribe(new SmsNotificationObserver());
    }

    public BookService bookService() { return bookService; }
    public PatronService patronService() { return patronService; }
    public LendingService lendingService() { return lendingService; }
    public ReservationService reservationService() { return reservationService; }
    public BranchService branchService() { return branchService; }
    public RecommendationService recommendationService() { return recommendationService; }
    public RecommendationStrategyFactory recommendationStrategyFactory() {
        return recommendationStrategyFactory;
    }
    public LoanRepository loanRepository() { return loanRepository; }
}
