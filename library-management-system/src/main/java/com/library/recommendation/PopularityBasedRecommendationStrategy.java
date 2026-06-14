package com.library.recommendation;

import com.library.model.Book;

import java.util.*;
import java.util.function.Function;

/**
 * Fallback strategy that recommends books the patron has not read yet,
 * ranked by overall library popularity supplied at construction time.
 */
public class PopularityBasedRecommendationStrategy implements RecommendationStrategy {

    private final Function<String, Long> popularityByIsbn;

    /** @param popularityByIsbn returns how many times an ISBN has been borrowed library-wide. */
    public PopularityBasedRecommendationStrategy(Function<String, Long> popularityByIsbn) {
        this.popularityByIsbn = popularityByIsbn;
    }

    @Override
    public List<Book> recommend(List<Book> borrowed, List<Book> catalogue, int limit) {
        Set<String> alreadyRead = new HashSet<>();
        for (Book b : borrowed) alreadyRead.add(b.getIsbn());

        return catalogue.stream()
                .filter(b -> !alreadyRead.contains(b.getIsbn()))
                .sorted(Comparator.comparingLong(
                        (Book b) -> popularityByIsbn.apply(b.getIsbn())).reversed())
                .limit(limit)
                .toList();
    }
}
