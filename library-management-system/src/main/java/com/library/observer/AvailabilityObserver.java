package com.library.observer;

/**
 * OBSERVER PATTERN — the observer side.
 *
 * <p>Anything that wants to react when a reserved book becomes available
 * (send an email, send an SMS, write an audit log...) implements this and
 * subscribes to the subject. Adding new channels needs no change to the
 * publisher: Open/Closed Principle.</p>
 */
public interface AvailabilityObserver {
    void onBookAvailable(BookAvailableEvent event);
}
