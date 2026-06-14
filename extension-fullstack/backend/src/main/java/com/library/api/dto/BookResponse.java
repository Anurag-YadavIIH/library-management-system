package com.library.api.dto;

public record BookResponse(
        String isbn,
        String title,
        String author,
        int publicationYear,
        String genre,
        int totalCopies,
        int availableCopies
) { }
