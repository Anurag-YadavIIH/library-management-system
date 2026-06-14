package com.library.api.repository;

import com.library.api.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LoanJpaRepository extends JpaRepository<LoanEntity, String> {
    List<LoanEntity> findByPatronId(String patronId);
    Optional<LoanEntity> findByIsbnAndPatronIdAndReturnDateIsNull(String isbn, String patronId);
    List<LoanEntity> findByReturnDateIsNull();
}
