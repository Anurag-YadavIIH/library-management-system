package com.library.exception;

/** Thrown when an operation is not valid for the current state (e.g. returning a copy that isn't on loan). */
public class InvalidOperationException extends LibraryException {
    public InvalidOperationException(String message) { super(message); }
}
