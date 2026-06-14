package com.library.service.impl;

import com.library.exception.BookNotAvailableException;
import com.library.exception.EntityNotFoundException;
import com.library.exception.InvalidOperationException;
import com.library.model.BookCopy;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.model.enums.CopyStatus;
import com.library.repository.BookCopyRepository;
import com.library.repository.LoanRepository;
import com.library.repository.PatronRepository;
import com.library.service.LendingService;
import com.library.service.ReservationService;
import com.library.util.IdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class LendingServiceImpl implements LendingService {

    private static final Logger log = LoggerFactory.getLogger(LendingServiceImpl.class);

    private static final int LOAN_PERIOD_DAYS = 14;

    private final BookCopyRepository copyRepository;
    private final LoanRepository loanRepository;
    private final PatronRepository patronRepository;
    private final ReservationService reservationService;
    private final IdGenerator loanIds = new IdGenerator("LOAN");

    public LendingServiceImpl(BookCopyRepository copyRepository,
                              LoanRepository loanRepository,
                              PatronRepository patronRepository,
                              ReservationService reservationService) {
        this.copyRepository = copyRepository;
        this.loanRepository = loanRepository;
        this.patronRepository = patronRepository;
        this.reservationService = reservationService;
    }

    @Override
    public Loan checkout(String patronId, String isbn) {
        return checkout(patronId, isbn, null);
    }

    @Override
    public Loan checkout(String patronId, String isbn, String branchId) {
        Patron patron = requirePatron(patronId);

        // 1) If a copy is being held for this patron via a reservation, use it.
        Optional<String> heldCopyId = reservationService.claimHeldCopy(patronId, isbn);
        BookCopy copy = heldCopyId
                .flatMap(copyRepository::findById)
                .orElseGet(() -> findAvailableCopy(isbn, branchId));

        if (copy == null) {
            log.warn("Checkout failed: no available copy of ISBN {} for patron {}", isbn, patronId);
            throw new BookNotAvailableException(
                    "No available copy of ISBN " + isbn
                            + (branchId == null ? "" : " at branch " + branchId));
        }

        copy.setStatus(CopyStatus.BORROWED);
        copyRepository.save(copy);

        LocalDate today = LocalDate.now();
        Loan loan = new Loan(loanIds.next(), copy.getCopyId(), isbn, patronId,
                today, today.plusDays(LOAN_PERIOD_DAYS));
        loanRepository.save(loan);
        patron.addToHistory(loan.getLoanId());
        patronRepository.save(patron);

        log.info("Checkout: patron {} -> copy {} (ISBN {}), due {}",
                patron.getName(), copy.getCopyId(), isbn, loan.getDueDate());
        return loan;
    }

    @Override
    public Loan returnCopy(String copyId) {
        BookCopy copy = copyRepository.findById(copyId)
                .orElseThrow(() -> new EntityNotFoundException("No copy with id " + copyId));

        Loan loan = loanRepository.findActiveLoanForCopy(copyId)
                .orElseThrow(() -> new InvalidOperationException(
                        "Copy " + copyId + " is not currently on loan"));

        loan.markReturned(LocalDate.now());
        loanRepository.save(loan);

        copy.setStatus(CopyStatus.AVAILABLE);
        copyRepository.save(copy);
        log.info("Return: copy {} (ISBN {}) returned by patron {}",
                copyId, copy.getIsbn(), loan.getPatronId());

        // Hand off to reservation system: may re-hold the copy and notify someone.
        reservationService.onCopyReturned(copy);
        return loan;
    }

    private BookCopy findAvailableCopy(String isbn, String branchId) {
        return copyRepository.findByIsbn(isbn).stream()
                .filter(c -> c.getStatus() == CopyStatus.AVAILABLE)
                .filter(c -> branchId == null || c.getBranchId().equals(branchId))
                .min(Comparator.comparing(BookCopy::getCopyId))
                .orElse(null);
    }

    private Patron requirePatron(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new EntityNotFoundException("No patron with id " + patronId));
    }
}
