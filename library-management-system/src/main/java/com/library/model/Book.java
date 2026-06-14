package com.library.model;

import java.util.Objects;

/**
 * Title-level catalog entry. A {@code Book} describes a work; the library may
 * own many physical {@link BookCopy} instances of the same book.
 *
 * <p>ISBN is treated as the natural identifier of a book.
 * Mutable fields (title/author/year/genre) can be updated via setters,
 * demonstrating encapsulation (validation lives inside the setters).</p>
 */
public class Book {

    private final String isbn;       // immutable identity
    private String title;
    private String author;
    private int publicationYear;
    private String genre;

    public Book(String isbn, String title, String author, int publicationYear, String genre) {
        this.isbn = requireText(isbn, "isbn");
        this.title = requireText(title, "title");
        this.author = requireText(author, "author");
        this.publicationYear = publicationYear;
        this.genre = genre == null ? "UNKNOWN" : genre;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getPublicationYear() { return publicationYear; }
    public String getGenre() { return genre; }

    public void setTitle(String title) { this.title = requireText(title, "title"); }
    public void setAuthor(String author) { this.author = requireText(author, "author"); }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }
    public void setGenre(String genre) { this.genre = (genre == null ? "UNKNOWN" : genre); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book book)) return false;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() { return Objects.hash(isbn); }

    @Override
    public String toString() {
        return "Book{isbn=%s, title='%s', author='%s', year=%d, genre=%s}"
                .formatted(isbn, title, author, publicationYear, genre);
    }
}
