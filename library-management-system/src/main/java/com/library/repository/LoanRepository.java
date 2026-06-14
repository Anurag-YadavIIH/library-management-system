package com.library.repository;

import com.library.model.Loan;
import java.util.List;
import java.util.Optional;

/** Repository for {@link Loan} entities with a few query helpers. */
public interface LoanRepository extends Repository<Loan, String> {
    List<Loan> findByPatron(String patronId);
    Optional<Loan> findActiveLoanForCopy(String copyId);
}
