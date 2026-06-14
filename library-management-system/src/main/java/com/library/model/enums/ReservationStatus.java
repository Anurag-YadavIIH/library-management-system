package com.library.model.enums;

/** Lifecycle status of a reservation request. */
public enum ReservationStatus {
    PENDING,    // waiting in queue, no copy yet
    AVAILABLE,  // a copy is now held for this patron
    FULFILLED,  // patron checked the held copy out
    CANCELLED
}
