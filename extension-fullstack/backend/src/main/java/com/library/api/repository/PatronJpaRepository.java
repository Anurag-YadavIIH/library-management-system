package com.library.api.repository;

import com.library.api.entity.PatronEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatronJpaRepository extends JpaRepository<PatronEntity, String> {
    boolean existsByEmail(String email);
}
