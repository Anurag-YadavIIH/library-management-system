package com.library.service;

import com.library.model.Loan;
import com.library.model.Patron;

import java.util.List;

/** Patron registration, updates and borrowing-history access. */
public interface PatronService {
    Patron addPatron(String name, String email);
    Patron addPatron(String patronId, String name, String email);
    Patron updatePatron(String patronId, String name, String email);
    Patron getPatron(String patronId);
    List<Patron> listPatrons();
    List<Loan> getBorrowingHistory(String patronId);
}
