package com.library.observer;

/** OBSERVER PATTERN — the subject (publisher) side. */
public interface AvailabilitySubject {
    void subscribe(AvailabilityObserver observer);
    void unsubscribe(AvailabilityObserver observer);
    void notifyBookAvailable(BookAvailableEvent event);
}
