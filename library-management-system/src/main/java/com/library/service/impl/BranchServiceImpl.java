package com.library.service.impl;

import com.library.exception.DuplicateEntityException;
import com.library.exception.EntityNotFoundException;
import com.library.exception.InvalidOperationException;
import com.library.model.BookCopy;
import com.library.model.Branch;
import com.library.model.enums.CopyStatus;
import com.library.repository.BookCopyRepository;
import com.library.repository.BranchRepository;
import com.library.service.BranchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BranchServiceImpl implements BranchService {

    private static final Logger log = LoggerFactory.getLogger(BranchServiceImpl.class);

    private final BranchRepository branchRepository;
    private final BookCopyRepository copyRepository;

    public BranchServiceImpl(BranchRepository branchRepository, BookCopyRepository copyRepository) {
        this.branchRepository = branchRepository;
        this.copyRepository = copyRepository;
    }

    @Override
    public Branch addBranch(String branchId, String name, String address) {
        if (branchRepository.existsById(branchId)) {
            throw new DuplicateEntityException("Branch already exists: " + branchId);
        }
        Branch branch = branchRepository.save(new Branch(branchId, name, address));
        log.info("Added branch {}", branch);
        return branch;
    }

    @Override
    public Branch getBranch(String branchId) {
        return requireBranch(branchId);
    }

    @Override
    public List<Branch> listBranches() {
        return branchRepository.findAll();
    }

    @Override
    public List<BookCopy> copiesAt(String branchId) {
        requireBranch(branchId);
        return copyRepository.findByBranch(branchId);
    }

    @Override
    public BookCopy transferCopy(String copyId, String toBranchId) {
        requireBranch(toBranchId);
        BookCopy copy = copyRepository.findById(copyId)
                .orElseThrow(() -> new EntityNotFoundException("No copy with id " + copyId));
        if (copy.getStatus() == CopyStatus.BORROWED) {
            throw new InvalidOperationException(
                    "Cannot transfer copy " + copyId + " while it is on loan");
        }
        String from = copy.getBranchId();
        copy.setStatus(CopyStatus.IN_TRANSIT);
        copy.setBranchId(toBranchId);
        copy.setStatus(CopyStatus.AVAILABLE);
        copyRepository.save(copy);
        log.info("Transferred copy {} from branch {} to branch {}", copyId, from, toBranchId);
        return copy;
    }

    private Branch requireBranch(String branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new EntityNotFoundException("No branch with id " + branchId));
    }
}
