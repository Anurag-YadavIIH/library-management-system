package com.library.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Tiny thread-safe sequential id generator used to mint loan/reservation/copy ids.
 * Kept deliberately simple — in-memory only, as the brief excludes persistence.
 */
public final class IdGenerator {

    private final String prefix;
    private final AtomicLong counter = new AtomicLong(1);

    public IdGenerator(String prefix) {
        this.prefix = prefix;
    }

    public String next() {
        return prefix + "-" + counter.getAndIncrement();
    }
}
