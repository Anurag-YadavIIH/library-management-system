package com.library.model;

import java.util.Objects;

/** A physical library branch. Copies belong to exactly one branch at a time. */
public class Branch {

    private final String branchId;
    private String name;
    private String address;

    public Branch(String branchId, String name, String address) {
        this.branchId = Objects.requireNonNull(branchId, "branchId");
        this.name = Objects.requireNonNull(name, "name");
        this.address = address == null ? "" : address;
    }

    public String getBranchId() { return branchId; }
    public String getName() { return name; }
    public String getAddress() { return address; }

    public void setName(String name) { this.name = Objects.requireNonNull(name); }
    public void setAddress(String address) { this.address = address == null ? "" : address; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Branch branch)) return false;
        return branchId.equals(branch.branchId);
    }

    @Override
    public int hashCode() { return Objects.hash(branchId); }

    @Override
    public String toString() {
        return "Branch{id=%s, name='%s'}".formatted(branchId, name);
    }
}
