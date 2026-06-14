package com.library.api;

import com.library.api.dto.BookRequest;
import com.library.api.dto.CheckoutRequest;
import com.library.api.dto.PatronRequest;
import com.library.api.dto.PatronResponse;
import com.library.api.exception.BadRequestException;
import com.library.api.exception.ConflictException;
import com.library.api.service.BookApiService;
import com.library.api.service.LendingApiService;
import com.library.api.service.PatronApiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class BookApiServiceTest {

    @Autowired BookApiService books;
    @Autowired PatronApiService patrons;
    @Autowired LendingApiService lending;

    @Test
    void addingDuplicateIsbnIsRejected() {
        books.addBook(new BookRequest("T-1", "Test Book", "Author", 2020, "Test", 2));
        assertThrows(ConflictException.class,
                () -> books.addBook(new BookRequest("T-1", "Other", "Author", 2020, "Test", 1)));
    }

    @Test
    void checkoutDecrementsAndReturnRestoresAvailability() {
        books.addBook(new BookRequest("T-2", "Lendable", "Author", 2020, "Test", 1));
        PatronResponse p = patrons.addPatron(new PatronRequest("Reader", "reader-t2@example.com"));

        var loan = lending.checkout("T-2", p.id());
        assertEquals(0, books.getByIsbn("T-2").availableCopies());

        // No copies left -> second checkout fails
        PatronResponse p2 = patrons.addPatron(new PatronRequest("Reader2", "reader2-t2@example.com"));
        assertThrows(BadRequestException.class, () -> lending.checkout("T-2", p2.id()));

        lending.returnBook(loan.id());
        assertEquals(1, books.getByIsbn("T-2").availableCopies());
    }
}
