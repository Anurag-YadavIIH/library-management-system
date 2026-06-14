package com.library.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic persistence abstraction (Repository pattern).
 *
 * <p>Depending on this interface rather than a concrete store is the
 * Dependency-Inversion Principle in action: services never know whether
 * data lives in a HashMap, a SQL database or a remote service.</p>
 *
 * @param <T>  entity type
 * @param <ID> identity type
 */
public interface Repository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean existsById(ID id);
    void deleteById(ID id);
}
