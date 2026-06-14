package com.library.api.entity;

import jakarta.persistence.*;

/** Catalogue entry: one row per ISBN. */
@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private String isbn;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(name = "publication_year")
    private int publicationYear;

    private String genre;

    /** Total number of physical copies owned across all branches. */
    @Column(name = "total_copies", nullable = false)
    private int totalCopies;

    /** Copies currently available for checkout. */
    @Column(name = "available_copies", nullable = false)
    private int availableCopies;

    protected BookEntity() { }

    public BookEntity(String isbn, String title, String author, int publicationYear,
                      String genre, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
}
