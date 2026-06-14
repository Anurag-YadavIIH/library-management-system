package com.library.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Second concrete observer, showing multiple channels can subscribe independently. */
public class SmsNotificationObserver implements AvailabilityObserver {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationObserver.class);

    @Override
    public void onBookAvailable(BookAvailableEvent event) {
        log.info("SMS -> {}: '{}' is ready for pickup.", event.patronName(), event.bookTitle());
    }
}
