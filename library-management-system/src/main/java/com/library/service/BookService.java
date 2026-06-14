package com.library.service;

import com.library.model.Book;
import com.library.model.BookCopy;
import com.library.model.enums.SearchType;

import java.util.List;

/** Book catalogue + physical-copy (inventory) management. */
public interface BookService {

    Book addBook(String isbn, String title, String author, int year, String genre);

    /** Adds {@code count} physical copies of a book to a branch. */
    List<BookCopy> addCopies(String isbn, String branchId, int count);

    Book updateBook(String isbn, String title, String author, int year, String genre);

    /** Removes a book and all its copies (only if no copy is currently on loan). */
    void removeBook(String isbn);

    Book getBook(String isbn);

    List<Book> listBooks();

    List<Book> search(SearchType type, String query);

    /** Total vs available copies of a book across the whole library. */
    long totalCopies(String isbn);
    long availableCopies(String isbn);
}
