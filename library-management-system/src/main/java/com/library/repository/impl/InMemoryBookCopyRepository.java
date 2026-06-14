package com.library.repository.impl;

import com.library.model.BookCopy;
import com.library.repository.BookCopyRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** HashMap-backed {@link BookCopyRepository} with inventory queries. */
public class InMemoryBookCopyRepository implements BookCopyRepository {

    private final Map<String, BookCopy> store = new ConcurrentHashMap<>();

    @Override public BookCopy save(BookCopy e) { store.put(e.getCopyId(), e); return e; }
    @Override public Optional<BookCopy> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<BookCopy> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsById(String id) { return store.containsKey(id); }
    @Override public void deleteById(String id) { store.remove(id); }

    @Override
    public List<BookCopy> findByIsbn(String isbn) {
        List<BookCopy> result = new ArrayList<>();
        for (BookCopy c : store.values()) {
            if (c.getIsbn().equals(isbn)) result.add(c);
        }
        return result;
    }

    @Override
    public List<BookCopy> findByBranch(String branchId) {
        List<BookCopy> result = new ArrayList<>();
        for (BookCopy c : store.values()) {
            if (c.getBranchId().equals(branchId)) result.add(c);
        }
        return result;
    }
}
