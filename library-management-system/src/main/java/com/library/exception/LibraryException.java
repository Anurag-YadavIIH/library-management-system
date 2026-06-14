package com.library.exception;

/** Base type for all domain-specific exceptions in the library system. */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) { super(message); }
}
