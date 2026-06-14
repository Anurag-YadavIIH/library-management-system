package com.library.api.controller;

import com.library.api.dto.CheckoutRequest;
import com.library.api.dto.LoanResponse;
import com.library.api.service.LendingApiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LendingController {

    private final LendingApiService service;

    public LendingController(LendingApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<LoanResponse> list() {
        return service.getAllLoans();
    }

    @PostMapping("/checkout")
    public LoanResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return service.checkout(request.isbn(), request.patronId());
    }

    @PostMapping("/{loanId}/return")
    public LoanResponse returnBook(@PathVariable String loanId) {
        return service.returnBook(loanId);
    }
}
