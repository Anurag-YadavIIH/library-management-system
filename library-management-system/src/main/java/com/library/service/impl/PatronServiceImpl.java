package com.library.service.impl;

import com.library.exception.DuplicateEntityException;
import com.library.exception.EntityNotFoundException;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.repository.LoanRepository;
import com.library.repository.PatronRepository;
import com.library.service.PatronService;
import com.library.util.IdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;

public class PatronServiceImpl implements PatronService {

    private static final Logger log = LoggerFactory.getLogger(PatronServiceImpl.class);

    private final PatronRepository patronRepository;
    private final LoanRepository loanRepository;
    private final IdGenerator patronIds = new IdGenerator("PAT");

    public PatronServiceImpl(PatronRepository patronRepository, LoanRepository loanRepository) {
        this.patronRepository = patronRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public Patron addPatron(String name, String email) {
        return addPatron(patronIds.next(), name, email);
    }

    @Override
    public Patron addPatron(String patronId, String name, String email) {
        if (patronRepository.existsById(patronId)) {
            throw new DuplicateEntityException("Patron already exists: " + patronId);
        }
        Patron patron = patronRepository.save(new Patron(patronId, name, email));
        log.info("Registered patron {}", patron);
        return patron;
    }

    @Override
    public Patron updatePatron(String patronId, String name, String email) {
        Patron patron = requirePatron(patronId);
        patron.setName(name);
        patron.setEmail(email);
        patronRepository.save(patron);
        log.info("Updated patron {}", patron);
        return patron;
    }

    @Override
    public Patron getPatron(String patronId) {
        return requirePatron(patronId);
    }

    @Override
    public List<Patron> listPatrons() {
        return patronRepository.findAll();
    }

    @Override
    public List<Loan> getBorrowingHistory(String patronId) {
        requirePatron(patronId);
        return loanRepository.findByPatron(patronId).stream()
                .sorted(Comparator.comparing(Loan::getCheckoutDate))
                .toList();
    }

    private Patron requirePatron(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new EntityNotFoundException("No patron with id " + patronId));
    }
}
