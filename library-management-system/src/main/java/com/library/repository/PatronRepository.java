package com.library.repository;

import com.library.model.Patron;

/** Repository for {@link Patron} entities, keyed by patronId. */
public interface PatronRepository extends Repository<Patron, String> {
}
