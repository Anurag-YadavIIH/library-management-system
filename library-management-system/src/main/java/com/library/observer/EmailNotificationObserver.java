package com.library.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete observer that "sends" an email. Persistence/real SMTP is out of
 * scope per the brief, so the notification is emitted through the logger,
 * which doubles as a demonstrable side effect.
 */
public class EmailNotificationObserver implements AvailabilityObserver {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationObserver.class);

    @Override
    public void onBookAvailable(BookAvailableEvent event) {
        log.info("EMAIL -> {} <{}>: Good news! '{}' (ISBN {}) you reserved is now available. "
                        + "Please pick it up within 48 hours.",
                event.patronName(), event.patronEmail(), event.bookTitle(), event.isbn());
    }
}
