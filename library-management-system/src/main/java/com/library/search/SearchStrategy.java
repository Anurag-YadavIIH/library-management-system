package com.library.search;

import com.library.model.Book;
import java.util.Collection;
import java.util.List;

/**
 * STRATEGY PATTERN — defines a family of interchangeable search algorithms.
 *
 * <p>New ways to search (by genre, by year, fuzzy match...) can be added as new
 * implementations without touching existing code: the Open/Closed Principle.</p>
 */
public interface SearchStrategy {
    List<Book> search(Collection<Book> books, String query);
}
