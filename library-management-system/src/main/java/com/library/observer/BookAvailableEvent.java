package com.library.observer;

/**
 * Immutable event payload published when a reserved book becomes available
 * for the next patron in the reservation queue.
 */
public record BookAvailableEvent(String isbn, String bookTitle, String patronId,
                                 String patronName, String patronEmail) {
}
