package com.library.service;

import com.library.model.Loan;

/** Checkout and return of book copies. */
public interface LendingService {

    /** Checks out an available (or reserved-for-this-patron) copy of a book. */
    Loan checkout(String patronId, String isbn);

    /** Checks out from a specific branch. */
    Loan checkout(String patronId, String isbn, String branchId);

    /** Returns a borrowed copy; triggers reservation fulfilment if anyone is waiting. */
    Loan returnCopy(String copyId);
}
