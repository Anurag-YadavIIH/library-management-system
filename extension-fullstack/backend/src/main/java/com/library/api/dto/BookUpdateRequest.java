package com.library.api.dto;

import jakarta.validation.constraints.Min;

public record BookUpdateRequest(
        String title,
        String author,
        @Min(0) Integer publicationYear,
        String genre,
        @Min(0) Integer totalCopies
) { }
