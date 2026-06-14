package com.library.model;

import com.library.model.enums.CopyStatus;
import java.util.Objects;

/**
 * A single physical copy of a {@link Book}, owned by a specific branch.
 * Inventory (available vs borrowed) is tracked at the copy level, which is
 * what makes multi-branch support and reservations natural.
 */
public class BookCopy {

    private final String copyId;     // immutable identity
    private final String isbn;       // which Book this is a copy of
    private String branchId;         // can change on transfer
    private CopyStatus status;

    public BookCopy(String copyId, String isbn, String branchId) {
        this.copyId = Objects.requireNonNull(copyId, "copyId");
        this.isbn = Objects.requireNonNull(isbn, "isbn");
        this.branchId = Objects.requireNonNull(branchId, "branchId");
        this.status = CopyStatus.AVAILABLE;
    }

    public String getCopyId() { return copyId; }
    public String getIsbn() { return isbn; }
    public String getBranchId() { return branchId; }
    public CopyStatus getStatus() { return status; }

    public void setBranchId(String branchId) { this.branchId = Objects.requireNonNull(branchId); }
    public void setStatus(CopyStatus status) { this.status = Objects.requireNonNull(status); }

    public boolean isAvailable() { return status == CopyStatus.AVAILABLE; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookCopy that)) return false;
        return copyId.equals(that.copyId);
    }

    @Override
    public int hashCode() { return Objects.hash(copyId); }

    @Override
    public String toString() {
        return "BookCopy{copyId=%s, isbn=%s, branch=%s, status=%s}"
                .formatted(copyId, isbn, branchId, status);
    }
}
