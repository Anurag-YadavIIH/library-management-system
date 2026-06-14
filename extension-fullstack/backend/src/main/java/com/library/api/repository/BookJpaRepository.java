package com.library.api.repository;

import com.library.api.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookJpaRepository extends JpaRepository<BookEntity, String> {

    @Query("""
            SELECT b FROM BookEntity b
            WHERE LOWER(b.title)  LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(b.isbn)   LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(b.genre)  LIKE LOWER(CONCAT('%', :q, '%'))
            """)
    List<BookEntity> search(@Param("q") String query);
}
