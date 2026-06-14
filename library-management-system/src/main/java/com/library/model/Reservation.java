package com.library.model;

import com.library.model.enums.ReservationStatus;
import java.time.LocalDateTime;
import java.util.Objects;

/** A patron's request to be queued for a book that has no available copies. */
public class Reservation {

    private final String reservationId;
    private final String isbn;
    private final String patronId;
    private final LocalDateTime createdAt;
    private ReservationStatus status;
    private String heldCopyId; // set when a returned copy is reserved for this patron

    public Reservation(String reservationId, String isbn, String patronId, LocalDateTime createdAt) {
        this.reservationId = Objects.requireNonNull(reservationId);
        this.isbn = Objects.requireNonNull(isbn);
        this.patronId = Objects.requireNonNull(patronId);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.status = ReservationStatus.PENDING;
    }

    public String getReservationId() { return reservationId; }
    public String getIsbn() { return isbn; }
    public String getPatronId() { return patronId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public ReservationStatus getStatus() { return status; }
    public String getHeldCopyId() { return heldCopyId; }

    public void setStatus(ReservationStatus status) { this.status = Objects.requireNonNull(status); }
    public void setHeldCopyId(String heldCopyId) { this.heldCopyId = heldCopyId; }

    @Override
    public String toString() {
        return "Reservation{id=%s, isbn=%s, patron=%s, status=%s, heldCopy=%s}"
                .formatted(reservationId, isbn, patronId, status, heldCopyId);
    }
}
