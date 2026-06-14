package com.library.api.service;

import com.library.api.dto.*;
import com.library.api.entity.PatronEntity;
import com.library.api.exception.ConflictException;
import com.library.api.exception.NotFoundException;
import com.library.api.mapper.LibraryMapper;
import com.library.api.repository.PatronJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PatronApiService {

    private static final Logger log = LoggerFactory.getLogger(PatronApiService.class);

    private final PatronJpaRepository repository;

    public PatronApiService(PatronJpaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PatronResponse addPatron(PatronRequest req) {
        if (repository.existsByEmail(req.email())) {
            throw new ConflictException("A patron with email " + req.email() + " already exists");
        }
        String id = "PAT-" + UUID.randomUUID().toString().substring(0, 8);
        PatronEntity entity = new PatronEntity(id, req.name(), req.email());
        repository.save(entity);
        log.info("Registered patron '{}' ({})", req.name(), id);
        return LibraryMapper.toPatronResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<PatronResponse> getAll() {
        return repository.findAll().stream().map(LibraryMapper::toPatronResponse).toList();
    }

    @Transactional(readOnly = true)
    public PatronResponse getById(String id) {
        return LibraryMapper.toPatronResponse(find(id));
    }

    @Transactional
    public PatronResponse updatePatron(String id, PatronRequest req) {
        PatronEntity patron = find(id);
        if (!patron.getEmail().equals(req.email()) && repository.existsByEmail(req.email())) {
            throw new ConflictException("Email " + req.email() + " is already in use");
        }
        patron.setName(req.name());
        patron.setEmail(req.email());
        log.info("Updated patron {}", id);
        return LibraryMapper.toPatronResponse(patron);
    }

    private PatronEntity find(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("No patron with id " + id));
    }
}
