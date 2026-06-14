package com.library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A library member. The patron keeps an immutable-from-outside borrowing
 * history (returned as an unmodifiable view) to protect its invariants —
 * an example of encapsulation.
 */
public class Patron {

    private final String patronId;
    private String name;
    private String email;
    private final List<String> borrowingHistory = new ArrayList<>(); // loanIds, chronological

    public Patron(String patronId, String name, String email) {
        this.patronId = Objects.requireNonNull(patronId, "patronId");
        this.name = requireText(name, "name");
        this.email = requireText(email, "email");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = requireText(name, "name"); }
    public void setEmail(String email) { this.email = requireText(email, "email"); }

    /** Records a completed/active loan in the patron's history. */
    public void addToHistory(String loanId) {
        borrowingHistory.add(Objects.requireNonNull(loanId));
    }

    /** Read-only view of the borrowing history. */
    public List<String> getBorrowingHistory() {
        return Collections.unmodifiableList(borrowingHistory);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron patron)) return false;
        return patronId.equals(patron.patronId);
    }

    @Override
    public int hashCode() { return Objects.hash(patronId); }

    @Override
    public String toString() {
        return "Patron{id=%s, name='%s', email='%s'}".formatted(patronId, name, email);
    }
}
