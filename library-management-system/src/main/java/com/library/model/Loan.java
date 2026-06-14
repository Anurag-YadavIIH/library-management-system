package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents one checkout of a {@link BookCopy} by a {@link Patron}.
 * A loan with a null {@code returnDate} is still active.
 */
public class Loan {

    private final String loanId;
    private final String copyId;
    private final String isbn;
    private final String patronId;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate; // null until returned

    public Loan(String loanId, String copyId, String isbn, String patronId,
                LocalDate checkoutDate, LocalDate dueDate) {
        this.loanId = Objects.requireNonNull(loanId);
        this.copyId = Objects.requireNonNull(copyId);
        this.isbn = Objects.requireNonNull(isbn);
        this.patronId = Objects.requireNonNull(patronId);
        this.checkoutDate = Objects.requireNonNull(checkoutDate);
        this.dueDate = Objects.requireNonNull(dueDate);
    }

    public String getLoanId() { return loanId; }
    public String getCopyId() { return copyId; }
    public String getIsbn() { return isbn; }
    public String getPatronId() { return patronId; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isActive() { return returnDate == null; }
    public boolean isOverdue(LocalDate asOf) { return isActive() && asOf.isAfter(dueDate); }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = Objects.requireNonNull(returnDate);
    }

    @Override
    public String toString() {
        return "Loan{id=%s, copy=%s, patron=%s, due=%s, returned=%s}"
                .formatted(loanId, copyId, patronId, dueDate, returnDate);
    }
}
