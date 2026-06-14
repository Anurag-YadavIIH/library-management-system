package com.library.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckoutRequest(
        @NotBlank String isbn,
        @NotBlank String patronId
) { }
