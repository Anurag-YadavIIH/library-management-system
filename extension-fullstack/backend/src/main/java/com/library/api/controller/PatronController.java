package com.library.api.controller;

import com.library.api.dto.*;
import com.library.api.service.LendingApiService;
import com.library.api.service.PatronApiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patrons")
public class PatronController {

    private final PatronApiService service;
    private final LendingApiService lendingService;

    public PatronController(PatronApiService service, LendingApiService lendingService) {
        this.service = service;
        this.lendingService = lendingService;
    }

    @GetMapping
    public List<PatronResponse> list() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public PatronResponse get(@PathVariable String id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatronResponse add(@Valid @RequestBody PatronRequest request) {
        return service.addPatron(request);
    }

    @PutMapping("/{id}")
    public PatronResponse update(@PathVariable String id, @Valid @RequestBody PatronRequest request) {
        return service.updatePatron(id, request);
    }

    @GetMapping("/{id}/history")
    public List<LoanResponse> history(@PathVariable String id) {
        return lendingService.getHistoryForPatron(id);
    }
}
