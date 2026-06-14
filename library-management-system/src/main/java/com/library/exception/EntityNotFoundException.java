package com.library.exception;

/** Thrown when a requested entity (book, patron, copy, branch...) does not exist. */
public class EntityNotFoundException extends LibraryException {
    public EntityNotFoundException(String message) { super(message); }
}
