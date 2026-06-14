package com.library.recommendation;

import com.library.model.Book;

import java.util.*;
import java.util.stream.Collectors;

/** Recommends other books by authors the patron has previously borrowed. */
public class AuthorBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public List<Book> recommend(List<Book> borrowed, List<Book> catalogue, int limit) {
        if (borrowed.isEmpty()) return List.of();

        Set<String> favouriteAuthors = borrowed.stream()
                .map(Book::getAuthor).collect(Collectors.toSet());
        Set<String> alreadyRead = borrowed.stream()
                .map(Book::getIsbn).collect(Collectors.toSet());

        return catalogue.stream()
                .filter(b -> !alreadyRead.contains(b.getIsbn()))
                .filter(b -> favouriteAuthors.contains(b.getAuthor()))
                .limit(limit)
                .toList();
    }
}
