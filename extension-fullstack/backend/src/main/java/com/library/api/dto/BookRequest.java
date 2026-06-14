package com.library.api.dto;

import jakarta.validation.constraints.*;

public record BookRequest(
        @NotBlank String isbn,
        @NotBlank String title,
        @NotBlank String author,
        @Min(0) int publicationYear,
        String genre,
        @Min(1) int totalCopies
) { }
