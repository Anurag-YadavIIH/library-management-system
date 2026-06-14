package com.library.api.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/** A checkout record linking a patron to a borrowed book. */
@Entity
@Table(name = "loans")
public class LoanEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private String id;

    @Column(nullable = false)
    private String isbn;

    @Column(name = "patron_id", nullable = false)
    private String patronId;

    @Column(name = "checkout_date", nullable = false)
    private LocalDate checkoutDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    protected LoanEntity() { }

    public LoanEntity(String id, String isbn, String patronId,
                      LocalDate checkoutDate, LocalDate dueDate) {
        this.id = id;
        this.isbn = isbn;
        this.patronId = patronId;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    public boolean isActive() { return returnDate == null; }

    public String getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getPatronId() { return patronId; }
    public LocalDate getCheckoutDate() { return checkoutDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
}
