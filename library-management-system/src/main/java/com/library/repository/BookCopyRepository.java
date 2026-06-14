package com.library.repository;

import com.library.model.BookCopy;
import java.util.List;

/** Repository for physical {@link BookCopy} entities with inventory queries. */
public interface BookCopyRepository extends Repository<BookCopy, String> {
    List<BookCopy> findByIsbn(String isbn);
    List<BookCopy> findByBranch(String branchId);
}
