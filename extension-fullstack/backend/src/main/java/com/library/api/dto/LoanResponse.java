package com.library.api.dto;

import java.time.LocalDate;

public record LoanResponse(
        String id,
        String isbn,
        String bookTitle,
        String patronId,
        String patronName,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate,
        boolean active,
        boolean overdue
) { }
