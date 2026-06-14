package com.library.repository.impl;

import com.library.model.Reservation;
import com.library.model.enums.ReservationStatus;
import com.library.repository.ReservationRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** HashMap-backed {@link ReservationRepository} preserving FIFO order by createdAt. */
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, Reservation> store = new ConcurrentHashMap<>();

    @Override public Reservation save(Reservation e) { store.put(e.getReservationId(), e); return e; }
    @Override public Optional<Reservation> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Reservation> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsById(String id) { return store.containsKey(id); }
    @Override public void deleteById(String id) { store.remove(id); }

    @Override
    public List<Reservation> findPendingByIsbn(String isbn) {
        return store.values().stream()
                .filter(r -> r.getIsbn().equals(isbn))
                .filter(r -> r.getStatus() == ReservationStatus.PENDING)
                .sorted(Comparator.comparing(Reservation::getCreatedAt))
                .toList();
    }

    @Override
    public List<Reservation> findByPatron(String patronId) {
        return store.values().stream()
                .filter(r -> r.getPatronId().equals(patronId))
                .sorted(Comparator.comparing(Reservation::getCreatedAt))
                .toList();
    }
}
