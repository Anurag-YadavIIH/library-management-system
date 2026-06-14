package com.library.search;

import com.library.model.Book;
import java.util.Collection;
import java.util.List;

/** Case-insensitive substring match on genre. */
public class GenreSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(Collection<Book> books, String query) {
        String q = query.toLowerCase();
        return books.stream()
                .filter(b -> b.getGenre().toLowerCase().contains(q))
                .toList();
    }
}
