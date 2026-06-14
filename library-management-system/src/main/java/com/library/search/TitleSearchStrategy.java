package com.library.search;

import com.library.model.Book;
import java.util.Collection;
import java.util.List;

/** Case-insensitive substring match on title. */
public class TitleSearchStrategy implements SearchStrategy {
    @Override
    public List<Book> search(Collection<Book> books, String query) {
        String q = query.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q))
                .toList();
    }
}
