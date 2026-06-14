package com.library.service.impl;

import com.library.exception.EntityNotFoundException;
import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.Patron;
import com.library.model.Reservation;
import com.library.model.enums.CopyStatus;
import com.library.model.enums.ReservationStatus;
import com.library.observer.AvailabilityObserver;
import com.library.observer.BookAvailableEvent;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import com.library.repository.ReservationRepository;
import com.library.service.ReservationService;
import com.library.util.IdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Reservation queue manager. Acts as the SUBJECT in the Observer pattern:
 * notification channels (email, SMS, ...) subscribe and are told whenever a
 * reserved book becomes available.
 */
public class ReservationServiceImpl implements ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationServiceImpl.class);

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final PatronRepository patronRepository;
    private final IdGenerator reservationIds = new IdGenerator("RES");

    // Observer registry — thread-safe for safe iteration during notification.
    private final List<AvailabilityObserver> observers = new CopyOnWriteArrayList<>();

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  BookRepository bookRepository,
                                  BookCopyRepository copyRepository,
                                  PatronRepository patronRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.patronRepository = patronRepository;
    }

    // ---- Observer (subject) side -------------------------------------------

    @Override
    public void subscribe(AvailabilityObserver observer) {
        observers.add(observer);
        log.debug("Subscribed observer {}", observer.getClass().getSimpleName());
    }

    @Override
    public void unsubscribe(AvailabilityObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyBookAvailable(BookAvailableEvent event) {
        for (AvailabilityObserver observer : observers) {
            observer.onBookAvailable(event);
        }
    }

    // ---- Reservation logic --------------------------------------------------

    @Override
    public Reservation reserve(String patronId, String isbn) {
        Patron patron = requirePatron(patronId);
        requireBook(isbn);
        Reservation reservation = new Reservation(
                reservationIds.next(), isbn, patronId, LocalDateTime.now());
        reservationRepository.save(reservation);
        log.info("Patron {} reserved ISBN {} (queue position {})",
                patron.getName(), isbn, pendingQueue(isbn).size());
        return reservation;
    }

    @Override
    public void onCopyReturned(BookCopy copy) {
        List<Reservation> queue = reservationRepository.findPendingByIsbn(copy.getIsbn());
        if (queue.isEmpty()) {
            return; // nobody waiting; copy stays AVAILABLE
        }
        Reservation next = queue.get(0); // FIFO
        next.setStatus(ReservationStatus.AVAILABLE);
        next.setHeldCopyId(copy.getCopyId());
        reservationRepository.save(next);

        copy.setStatus(CopyStatus.RESERVED);
        copyRepository.save(copy);

        Book book = bookRepository.findById(copy.getIsbn()).orElseThrow();
        Patron patron = patronRepository.findById(next.getPatronId()).orElseThrow();

        log.info("Copy {} held for next reservation {} (patron {})",
                copy.getCopyId(), next.getReservationId(), patron.getName());

        // Publish to all observers (Observer pattern in action).
        notifyBookAvailable(new BookAvailableEvent(
                book.getIsbn(), book.getTitle(),
                patron.getPatronId(), patron.getName(), patron.getEmail()));
    }

    @Override
    public Optional<String> claimHeldCopy(String patronId, String isbn) {
        return reservationRepository.findByPatron(patronId).stream()
                .filter(r -> r.getIsbn().equals(isbn))
                .filter(r -> r.getStatus() == ReservationStatus.AVAILABLE)
                .findFirst()
                .map(r -> {
                    r.setStatus(ReservationStatus.FULFILLED);
                    reservationRepository.save(r);
                    log.info("Patron {} claimed held copy {} for ISBN {}",
                            patronId, r.getHeldCopyId(), isbn);
                    return r.getHeldCopyId();
                });
    }

    @Override
    public List<Reservation> reservationsForPatron(String patronId) {
        return reservationRepository.findByPatron(patronId);
    }

    @Override
    public List<Reservation> pendingQueue(String isbn) {
        return reservationRepository.findPendingByIsbn(isbn);
    }

    private Patron requirePatron(String id) {
        return patronRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No patron with id " + id));
    }

    private Book requireBook(String isbn) {
        return bookRepository.findById(isbn)
                .orElseThrow(() -> new EntityNotFoundException("No book with ISBN " + isbn));
    }
}
