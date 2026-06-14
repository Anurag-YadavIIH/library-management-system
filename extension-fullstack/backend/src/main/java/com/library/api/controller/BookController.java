package com.library.api.controller;

import com.library.api.dto.*;
import com.library.api.service.BookApiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookApiService service;

    public BookController(BookApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookResponse> list(@RequestParam(value = "q", required = false) String q) {
        return service.search(q);
    }

    @GetMapping("/{isbn}")
    public BookResponse get(@PathVariable String isbn) {
        return service.getByIsbn(isbn);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse add(@Valid @RequestBody BookRequest request) {
        return service.addBook(request);
    }

    @PutMapping("/{isbn}")
    public BookResponse update(@PathVariable String isbn, @Valid @RequestBody BookUpdateRequest request) {
        return service.updateBook(isbn, request);
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> delete(@PathVariable String isbn) {
        service.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }
}
