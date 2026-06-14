package com.library.exception;

/** Thrown when a checkout is attempted but no copy is available. */
public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String message) { super(message); }
}
