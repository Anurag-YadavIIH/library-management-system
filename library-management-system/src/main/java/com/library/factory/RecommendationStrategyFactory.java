package com.library.factory;

import com.library.model.enums.RecommendationType;
import com.library.recommendation.AuthorBasedRecommendationStrategy;
import com.library.recommendation.GenreBasedRecommendationStrategy;
import com.library.recommendation.PopularityBasedRecommendationStrategy;
import com.library.recommendation.RecommendationStrategy;

import java.util.function.Function;

/**
 * FACTORY PATTERN — builds the requested {@link RecommendationStrategy}.
 * The popularity strategy needs library-wide borrow counts, supplied as a function.
 */
public class RecommendationStrategyFactory {

    public RecommendationStrategy create(RecommendationType type,
                                         Function<String, Long> popularityByIsbn) {
        return switch (type) {
            case GENRE_BASED -> new GenreBasedRecommendationStrategy();
            case AUTHOR_BASED -> new AuthorBasedRecommendationStrategy();
            case POPULARITY_BASED -> new PopularityBasedRecommendationStrategy(popularityByIsbn);
        };
    }
}
