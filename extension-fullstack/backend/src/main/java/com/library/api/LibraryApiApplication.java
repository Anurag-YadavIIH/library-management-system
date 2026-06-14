package com.library.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Library Management System REST API.
 *
 * <p>This Spring Boot application is the optional full-stack extension layer that sits
 * on top of the core LLD project. It exposes the library domain (books, patrons,
 * lending, branches) over HTTP and persists state in PostgreSQL via Spring Data JPA.</p>
 */
@SpringBootApplication
public class LibraryApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibraryApiApplication.class, args);
    }
}
