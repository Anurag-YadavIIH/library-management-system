package com.library.api.config;

import com.library.api.dto.*;
import com.library.api.service.BookApiService;
import com.library.api.service.LendingApiService;
import com.library.api.service.PatronApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds a handful of books and patrons on startup so the UI is not empty.
 * Skipped under the "test" profile.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final BookApiService books;
    private final PatronApiService patrons;
    private final LendingApiService lending;

    public DataSeeder(BookApiService books, PatronApiService patrons, LendingApiService lending) {
        this.books = books;
        this.patrons = patrons;
        this.lending = lending;
    }

    @Override
    public void run(String... args) {
        if (!books.getAll().isEmpty()) {
            log.info("Data already present, skipping seed");
            return;
        }
        log.info("Seeding demo data...");

        books.addBook(new BookRequest("978-0134685991", "Effective Java", "Joshua Bloch", 2018, "Programming", 4));
        books.addBook(new BookRequest("978-0132350884", "Clean Code", "Robert C. Martin", 2008, "Programming", 1));
        books.addBook(new BookRequest("978-0201633610", "Design Patterns", "Erich Gamma", 1994, "Programming", 3));
        books.addBook(new BookRequest("978-0596007126", "Head First Design Patterns", "Eric Freeman", 2004, "Programming", 2));
        books.addBook(new BookRequest("978-0747532699", "Harry Potter and the Philosopher's Stone", "J.K. Rowling", 1997, "Fantasy", 5));
        books.addBook(new BookRequest("978-0544003415", "The Lord of the Rings", "J.R.R. Tolkien", 1954, "Fantasy", 3));

        List<PatronResponse> created = List.of(
                patrons.addPatron(new PatronRequest("Alice Johnson", "alice@example.com")),
                patrons.addPatron(new PatronRequest("Bob Smith", "bob@example.com")),
                patrons.addPatron(new PatronRequest("Carol Davis", "carol@example.com"))
        );

        // A couple of active loans for a realistic dashboard.
        lending.checkout("978-0132350884", created.get(1).id());
        lending.checkout("978-0134685991", created.get(0).id());

        log.info("Seed complete: {} books, {} patrons", books.getAll().size(), patrons.getAll().size());
    }
}
