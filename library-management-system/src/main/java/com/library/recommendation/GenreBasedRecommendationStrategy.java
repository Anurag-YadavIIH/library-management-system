package com.library.recommendation;

import com.library.model.Book;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Recommends books in the genres the patron borrows most, excluding books
 * already borrowed. Uses a frequency Map to rank genres efficiently.
 */
public class GenreBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(List<Book> borrowed, List<Book> catalogue, int limit) {
        if (borrowed.isEmpty()) return List.of();

        // Count genre frequency in borrowing history.
        Map<String, Long> genreScore = borrowed.stream()
                .collect(Collectors.groupingBy(Book::getGenre, Collectors.counting()));

        Set<String> alreadyRead = borrowed.stream()
                .map(Book::getIsbn).collect(Collectors.toSet());

        return catalogue.stream()
                .filter(b -> !alreadyRead.contains(b.getIsbn()))
                .filter(b -> genreScore.containsKey(b.getGenre()))
                .sorted(Comparator.comparingLong(
                        (Book b) -> genreScore.getOrDefault(b.getGenre(), 0L)).reversed())
                .limit(limit)
                .toList();
    }
}
