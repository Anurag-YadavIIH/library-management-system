package com.library.repository.impl;

import com.library.model.Book;
import com.library.repository.BookRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** HashMap-backed {@link BookRepository}. Keyed by ISBN. */
public class InMemoryBookRepository implements BookRepository {

    private final Map<String, Book> store = new ConcurrentHashMap<>();

    @Override
    public Book save(Book entity) {
        store.put(entity.getIsbn(), entity);
        return entity;
    }

    @Override
    public Optional<Book> findById(String isbn) {
        return Optional.ofNullable(store.get(isbn));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public boolean existsById(String isbn) {
        return store.containsKey(isbn);
    }

    @Override
    public void deleteById(String isbn) {
        store.remove(isbn);
    }
}
