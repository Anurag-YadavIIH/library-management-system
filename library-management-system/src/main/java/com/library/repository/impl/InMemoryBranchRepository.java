package com.library.repository.impl;

import com.library.model.Branch;
import com.library.repository.BranchRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** HashMap-backed {@link BranchRepository}. */
public class InMemoryBranchRepository implements BranchRepository {

    private final Map<String, Branch> store = new ConcurrentHashMap<>();

    @Override public Branch save(Branch e) { store.put(e.getBranchId(), e); return e; }
    @Override public Optional<Branch> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Branch> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsById(String id) { return store.containsKey(id); }
    @Override public void deleteById(String id) { store.remove(id); }
}
