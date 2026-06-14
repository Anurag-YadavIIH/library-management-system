package com.library.repository;

import com.library.model.Book;

/** Repository for title-level {@link Book} entities, keyed by ISBN. */
public interface BookRepository extends Repository<Book, String> {
}
