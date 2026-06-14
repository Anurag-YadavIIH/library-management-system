package com.library.exception;

/** Thrown when attempting to add an entity whose identity already exists. */
public class DuplicateEntityException extends LibraryException {
    public DuplicateEntityException(String message) { super(message); }
}
