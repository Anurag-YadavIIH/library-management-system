package com.library.search;

import com.library.model.Book;
import java.util.Collection;
import java.util.List;

/** Exact match on ISBN. */
public class IsbnSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(Collection<Book> books, String query) {
        return books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(query.trim()))
                .toList();
    }
}
