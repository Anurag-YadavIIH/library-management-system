package com.library.service;

import com.library.model.Book;
import com.library.recommendation.RecommendationStrategy;

import java.util.List;

/** Generates book recommendations for a patron using a pluggable strategy. */
public interface RecommendationService {
    List<Book> recommend(String patronId, RecommendationStrategy strategy, int limit);
}
