package com.library;

import com.library.app.LibraryContext;
import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.enums.RecommendationType;
import com.library.model.enums.SearchType;
import com.library.recommendation.RecommendationStrategy;
import com.library.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class SearchAndRecommendationTest {

    private LibraryContext ctx;
    private BookService books;
    private PatronService patrons;
    private LendingService lending;
    private RecommendationService recommender;

    @BeforeEach
    void setUp() {
        ctx = new LibraryContext();
        books = ctx.bookService();
        patrons = ctx.patronService();
        lending = ctx.lendingService();
        recommender = ctx.recommendationService();
        ctx.branchService().addBranch("BR1", "Main", "addr");
        books.addBook("i1", "Clean Code", "Martin", 2008, "Software");
        books.addBook("i2", "Effective Java", "Bloch", 2018, "Software");
        books.addBook("i3", "Sapiens", "Harari", 2011, "History");
        for (String i : List.of("i1", "i2", "i3")) books.addCopies(i, "BR1", 2);
    }

    @Test
    void searchByTitleAuthorIsbnGenre() {
        assertEquals(1, books.search(SearchType.TITLE, "clean").size());
        assertEquals(1, books.search(SearchType.AUTHOR, "Bloch").size());
        assertEquals(1, books.search(SearchType.ISBN, "i3").size());
        assertEquals(2, books.search(SearchType.GENRE, "Software").size());
    }

    @Test
    void genreBasedRecommendationExcludesAlreadyRead() {
        Patron p = patrons.addPatron("Reader", "r@x.com");
        lending.checkout(p.getPatronId(), "i1"); // borrows a Software book

        Function<String, Long> popularity = isbn -> 0L;
        RecommendationStrategy strat = ctx.recommendationStrategyFactory()
                .create(RecommendationType.GENRE_BASED, popularity);

        List<Book> recs = recommender.recommend(p.getPatronId(), strat, 5);

        assertFalse(recs.isEmpty());
        assertTrue(recs.stream().noneMatch(b -> b.getIsbn().equals("i1")));   // not the borrowed one
        assertTrue(recs.stream().allMatch(b -> b.getGenre().equals("Software"))); // same genre
    }
}
