package com.library.repository.impl;

import com.library.model.Patron;
import com.library.repository.PatronRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** HashMap-backed {@link PatronRepository}. */
public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> store = new ConcurrentHashMap<>();

    @Override public Patron save(Patron e) { store.put(e.getPatronId(), e); return e; }
    @Override public Optional<Patron> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Patron> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsById(String id) { return store.containsKey(id); }
    @Override public void deleteById(String id) { store.remove(id); }
}
