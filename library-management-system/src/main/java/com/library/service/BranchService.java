package com.library.service;

import com.library.model.Branch;
import com.library.model.BookCopy;

import java.util.List;

/** Multi-branch management and inter-branch transfers. */
public interface BranchService {
    Branch addBranch(String branchId, String name, String address);
    Branch getBranch(String branchId);
    List<Branch> listBranches();
    List<BookCopy> copiesAt(String branchId);

    /** Transfers a single copy from its current branch to another branch. */
    BookCopy transferCopy(String copyId, String toBranchId);
}
