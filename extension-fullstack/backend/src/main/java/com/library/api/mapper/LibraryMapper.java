package com.library.api.mapper;

import com.library.api.dto.*;
import com.library.api.entity.*;
import java.time.LocalDate;

/** Pure-function conversions between entities and DTOs. */
public final class LibraryMapper {

    private LibraryMapper() { }

    public static BookResponse toBookResponse(BookEntity b) {
        return new BookResponse(b.getIsbn(), b.getTitle(), b.getAuthor(),
                b.getPublicationYear(), b.getGenre(), b.getTotalCopies(), b.getAvailableCopies());
    }

    public static PatronResponse toPatronResponse(PatronEntity p) {
        return new PatronResponse(p.getId(), p.getName(), p.getEmail());
    }

    public static LoanResponse toLoanResponse(LoanEntity l, String bookTitle, String patronName) {
        boolean overdue = l.isActive() && l.getDueDate().isBefore(LocalDate.now());
        return new LoanResponse(l.getId(), l.getIsbn(), bookTitle, l.getPatronId(), patronName,
                l.getCheckoutDate(), l.getDueDate(), l.getReturnDate(), l.isActive(), overdue);
    }
}
