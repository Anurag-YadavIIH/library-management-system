package com.library.factory;

import com.library.model.enums.SearchType;
import com.library.search.*;

import java.util.Map;

/**
 * FACTORY PATTERN — hands back the right {@link SearchStrategy} for a
 * {@link SearchType}, so callers don't depend on concrete strategy classes.
 */
public class SearchStrategyFactory {

    private final Map<SearchType, SearchStrategy> strategies = Map.of(
            SearchType.TITLE,  new TitleSearchStrategy(),
            SearchType.AUTHOR, new AuthorSearchStrategy(),
            SearchType.ISBN,   new IsbnSearchStrategy(),
            SearchType.GENRE,  new GenreSearchStrategy()
    );

    public SearchStrategy create(SearchType type) {
        SearchStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("No search strategy for type: " + type);
        }
        return strategy;
    }
}
