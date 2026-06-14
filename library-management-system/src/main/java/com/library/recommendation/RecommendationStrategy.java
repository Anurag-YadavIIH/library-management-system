package com.library.recommendation;

import com.library.model.Book;
import java.util.List;

/**
 * STRATEGY PATTERN (second application) — interchangeable recommendation
 * algorithms based on a patron's borrowing history.
 */
public interface RecommendationStrategy {

    /**
     * @param borrowed    books the patron has already borrowed
     * @param catalogue   all books in the library
     * @param limit       max number of recommendations
     * @return ordered list of recommended books (best first)
     */
    List<Book> recommend(List<Book> borrowed, List<Book> catalogue, int limit);
}
