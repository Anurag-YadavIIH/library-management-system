package com.library;

import com.library.app.LibraryContext;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.model.enums.ReservationStatus;
import com.library.observer.AvailabilityObserver;
import com.library.observer.BookAvailableEvent;
import com.library.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationObserverTest {

    private LibraryContext ctx;
    private BookService books;
    private PatronService patrons;
    private LendingService lending;
    private ReservationService reservations;

    @BeforeEach
    void setUp() {
        ctx = new LibraryContext();
        books = ctx.bookService();
        patrons = ctx.patronService();
        lending = ctx.lendingService();
        reservations = ctx.reservationService();
        ctx.branchService().addBranch("BR1", "Main", "addr");
        books.addBook("isbn-1", "Solo Copy", "Author", 2021, "Tech");
        books.addCopies("isbn-1", "BR1", 1);
    }

    @Test
    void observerIsNotifiedWhenReservedBookReturned() {
        List<BookAvailableEvent> captured = new ArrayList<>();
        AvailabilityObserver spy = captured::add;
        reservations.subscribe(spy);

        Patron holder = patrons.addPatron("Holder", "h@x.com");
        Patron waiter = patrons.addPatron("Waiter", "w@x.com");

        Loan loan = lending.checkout(holder.getPatronId(), "isbn-1");
        reservations.reserve(waiter.getPatronId(), "isbn-1");

        lending.returnCopy(loan.getCopyId());

        assertEquals(1, captured.size(), "waiter should be notified exactly once");
        assertEquals(waiter.getPatronId(), captured.get(0).patronId());
        assertEquals("isbn-1", captured.get(0).isbn());
    }

    @Test
    void waiterCanClaimHeldCopyAndQueueClears() {
        Patron holder = patrons.addPatron("Holder", "h@x.com");
        Patron waiter = patrons.addPatron("Waiter", "w@x.com");

        Loan loan = lending.checkout(holder.getPatronId(), "isbn-1");
        var res = reservations.reserve(waiter.getPatronId(), "isbn-1");
        lending.returnCopy(loan.getCopyId());

        // a different patron still cannot grab the held copy
        Patron stranger = patrons.addPatron("Stranger", "s@x.com");
        assertThrows(RuntimeException.class,
                () -> lending.checkout(stranger.getPatronId(), "isbn-1"));

        // the waiter can
        Loan claim = lending.checkout(waiter.getPatronId(), "isbn-1");
        assertNotNull(claim.getLoanId());
        assertEquals(ReservationStatus.FULFILLED,
                reservations.reservationsForPatron(waiter.getPatronId()).get(0).getStatus());
        assertTrue(reservations.pendingQueue("isbn-1").isEmpty());
    }
}
