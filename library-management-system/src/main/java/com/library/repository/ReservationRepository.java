package com.library.repository;

import com.library.model.Reservation;
import java.util.List;

/** Repository for {@link Reservation} entities, with FIFO-queue queries per ISBN. */
public interface ReservationRepository extends Repository<Reservation, String> {
    /** Pending reservations for a book, ordered oldest-first (FIFO). */
    List<Reservation> findPendingByIsbn(String isbn);
    List<Reservation> findByPatron(String patronId);
}
