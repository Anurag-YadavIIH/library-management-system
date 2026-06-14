package com.library.repository.impl;

import com.library.model.Loan;
import com.library.repository.LoanRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** HashMap-backed {@link LoanRepository}. */
public class InMemoryLoanRepository implements LoanRepository {

    private final Map<String, Loan> store = new ConcurrentHashMap<>();

    @Override public Loan save(Loan e) { store.put(e.getLoanId(), e); return e; }
    @Override public Optional<Loan> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Loan> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsById(String id) { return store.containsKey(id); }
    @Override public void deleteById(String id) { store.remove(id); }

    @Override
    public List<Loan> findByPatron(String patronId) {
        List<Loan> result = new ArrayList<>();
        for (Loan l : store.values()) {
            if (l.getPatronId().equals(patronId)) result.add(l);
        }
        return result;
    }

    @Override
    public Optional<Loan> findActiveLoanForCopy(String copyId) {
        for (Loan l : store.values()) {
            if (l.getCopyId().equals(copyId) && l.isActive()) return Optional.of(l);
        }
        return Optional.empty();
    }
}
