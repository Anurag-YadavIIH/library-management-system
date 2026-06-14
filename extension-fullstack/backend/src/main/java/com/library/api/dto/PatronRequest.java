package com.library.api.dto;

import jakarta.validation.constraints.*;

public record PatronRequest(
        @NotBlank String name,
        @NotBlank @Email String email
) { }
