package com.library.service;

import com.library.model.BookCopy;
import com.library.model.Reservation;
import com.library.observer.AvailabilitySubject;

import java.util.List;
import java.util.Optional;

/**
 * Reservation queue + availability notifications.
 * Extends {@link AvailabilitySubject}: it is the publisher in the Observer pattern.
 */
public interface ReservationService extends AvailabilitySubject {

    /** Queues a patron for a book (typically when no copies are available). */
    Reservation reserve(String patronId, String isbn);

    /**
     * Called by the lending service when a copy is returned. If patrons are
     * waiting, the copy is held for the next in line and observers are notified.
     */
    void onCopyReturned(BookCopy copy);

    /**
     * If the patron has a copy held for them for this ISBN, returns the held
     * copyId and marks the reservation fulfilled.
     */
    Optional<String> claimHeldCopy(String patronId, String isbn);

    List<Reservation> reservationsForPatron(String patronId);
    List<Reservation> pendingQueue(String isbn);
}
