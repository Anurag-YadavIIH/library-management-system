package com.library.app;

import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.Loan;
import com.library.model.enums.RecommendationType;
import com.library.model.enums.SearchType;
import com.library.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Function;

/**
 * Scripted, end-to-end demonstration of the Library Management System.
 * Run with:  mvn -q exec:java   (or)   java -jar target/library-management-system.jar
 */
public class LibraryDemo {

    private static final Logger log = LoggerFactory.getLogger(LibraryDemo.class);

    public static void main(String[] args) {
        LibraryContext ctx = new LibraryContext();
        BookService books = ctx.bookService();
        PatronService patrons = ctx.patronService();
        LendingService lending = ctx.lendingService();
        ReservationService reservations = ctx.reservationService();
        BranchService branches = ctx.branchService();
        RecommendationService recommender = ctx.recommendationService();

        banner("1. BRANCHES");
        branches.addBranch("BR-CENTRAL", "Central Library", "1 Main St");
        branches.addBranch("BR-NORTH", "North Branch", "42 North Ave");

        banner("2. BOOK + INVENTORY MANAGEMENT");
        books.addBook("978-0", "Clean Code", "Robert C. Martin", 2008, "Software");
        books.addBook("978-1", "The Pragmatic Programmer", "Andrew Hunt", 1999, "Software");
        books.addBook("978-2", "Refactoring", "Martin Fowler", 1999, "Software");
        books.addBook("978-3", "Sapiens", "Yuval Noah Harari", 2011, "History");
        books.addBook("978-4", "Effective Java", "Joshua Bloch", 2018, "Software");

        books.addCopies("978-0", "BR-CENTRAL", 1); // only ONE copy -> good for reservation demo
        books.addCopies("978-1", "BR-CENTRAL", 2);
        books.addCopies("978-2", "BR-NORTH", 2);
        books.addCopies("978-3", "BR-CENTRAL", 1);
        books.addCopies("978-4", "BR-NORTH", 2);

        banner("3. PATRONS");
        var alice = patrons.addPatron("Alice", "alice@example.com");
        var bob = patrons.addPatron("Bob", "bob@example.com");
        var carol = patrons.addPatron("Carol", "carol@example.com");

        banner("4. SEARCH (Strategy pattern)");
        log.info("By title 'java': {}", titles(books.search(SearchType.TITLE, "java")));
        log.info("By author 'Fowler': {}", titles(books.search(SearchType.AUTHOR, "Fowler")));
        log.info("By ISBN '978-3': {}", titles(books.search(SearchType.ISBN, "978-3")));
        log.info("By genre 'Software': {}", titles(books.search(SearchType.GENRE, "Software")));

        banner("5. LENDING (checkout / return)");
        Loan l1 = lending.checkout(alice.getPatronId(), "978-1"); // Pragmatic Programmer
        lending.checkout(alice.getPatronId(), "978-2");           // Refactoring
        lending.checkout(bob.getPatronId(), "978-4");             // Effective Java
        Loan cleanCodeLoan = lending.checkout(bob.getPatronId(), "978-0"); // the ONLY Clean Code copy
        log.info("Clean Code available copies now: {}", books.availableCopies("978-0"));

        banner("6. RESERVATION + OBSERVER notifications");
        // Clean Code has no available copy; Carol reserves it.
        reservations.reserve(carol.getPatronId(), "978-0");
        // Bob returns Clean Code -> Carol should be notified via Email + SMS observers.
        lending.returnCopy(cleanCodeLoan.getCopyId());
        // Carol now claims the held copy.
        Loan carolLoan = lending.checkout(carol.getPatronId(), "978-0");
        log.info("Carol successfully checked out held copy {}", carolLoan.getCopyId());

        banner("7. MULTI-BRANCH TRANSFER");
        List<BookCopy> northRefactoring = branches.copiesAt("BR-NORTH").stream()
                .filter(c -> c.getIsbn().equals("978-2")).toList();
        if (!northRefactoring.isEmpty()) {
            branches.transferCopy(northRefactoring.get(0).getCopyId(), "BR-CENTRAL");
        }

        banner("8. BORROWING HISTORY");
        for (Loan loan : patrons.getBorrowingHistory(alice.getPatronId())) {
            log.info("Alice borrowed ISBN {} (loan {})", loan.getIsbn(), loan.getLoanId());
        }

        banner("9. RECOMMENDATIONS (Strategy + Factory)");
        Function<String, Long> popularity = isbn ->
                ctx.loanRepository().findAll().stream()
                        .filter(loan -> loan.getIsbn().equals(isbn)).count();

        var genreStrategy = ctx.recommendationStrategyFactory()
                .create(RecommendationType.GENRE_BASED, popularity);
        log.info("Genre-based for Alice: {}",
                titles(recommender.recommend(alice.getPatronId(), genreStrategy, 3)));

        var authorStrategy = ctx.recommendationStrategyFactory()
                .create(RecommendationType.AUTHOR_BASED, popularity);
        log.info("Author-based for Bob: {}",
                titles(recommender.recommend(bob.getPatronId(), authorStrategy, 3)));

        var popularityStrategy = ctx.recommendationStrategyFactory()
                .create(RecommendationType.POPULARITY_BASED, popularity);
        log.info("Popularity-based for Carol: {}",
                titles(recommender.recommend(carol.getPatronId(), popularityStrategy, 3)));

        banner("DEMO COMPLETE");
    }

    private static List<String> titles(List<Book> books) {
        return books.stream().map(Book::getTitle).toList();
    }

    private static void banner(String text) {
        log.info("==================== {} ====================", text);
    }
}
