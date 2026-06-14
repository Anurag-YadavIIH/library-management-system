package com.library;

import com.library.app.LibraryContext;
import com.library.exception.BookNotAvailableException;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.service.BookService;
import com.library.service.LendingService;
import com.library.service.PatronService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LendingServiceTest {

    private LibraryContext ctx;
    private BookService books;
    private PatronService patrons;
    private LendingService lending;

    @BeforeEach
    void setUp() {
        ctx = new LibraryContext();
        books = ctx.bookService();
        patrons = ctx.patronService();
        lending = ctx.lendingService();
        ctx.branchService().addBranch("BR1", "Main", "addr");
        books.addBook("isbn-1", "Test Book", "Author A", 2020, "Tech");
        books.addCopies("isbn-1", "BR1", 1);
    }

    @Test
    void checkoutReducesAvailability() {
        Patron p = patrons.addPatron("P", "p@x.com");
        assertEquals(1, books.availableCopies("isbn-1"));

        Loan loan = lending.checkout(p.getPatronId(), "isbn-1");

        assertNotNull(loan.getLoanId());
        assertTrue(loan.isActive());
        assertEquals(0, books.availableCopies("isbn-1"));
    }

    @Test
    void checkoutFailsWhenNoCopyAvailable() {
        Patron p1 = patrons.addPatron("P1", "p1@x.com");
        Patron p2 = patrons.addPatron("P2", "p2@x.com");
        lending.checkout(p1.getPatronId(), "isbn-1");

        assertThrows(BookNotAvailableException.class,
                () -> lending.checkout(p2.getPatronId(), "isbn-1"));
    }

    @Test
    void returnRestoresAvailabilityAndRecordsHistory() {
        Patron p = patrons.addPatron("P", "p@x.com");
        Loan loan = lending.checkout(p.getPatronId(), "isbn-1");

        lending.returnCopy(loan.getCopyId());

        assertEquals(1, books.availableCopies("isbn-1"));
        assertFalse(loan.isActive());
        assertEquals(1, patrons.getBorrowingHistory(p.getPatronId()).size());
    }
}
