package com.hometutors.repository;

import com.hometutors.domain.Identifiable;

import java.util.List;
import java.util.Optional;

/**
 * Generic data-access contract shared by every repository.
 * Services depend on these interfaces only, never on a storage implementation.
 *
 * @param <T> the stored entity type
 */
public interface CrudRepository<T extends Identifiable> {

    /** Reserves a new unique id for an entity that is about to be created. */
    long nextId();

    /** Inserts the entity, or replaces the stored entity with the same id. */
    T save(T entity);

    Optional<T> findById(long id);

    /** Returns every stored entity ordered by id, as an unmodifiable list. */
    List<T> findAll();

    boolean existsById(long id);

    /** Removes the entity; returns {@code true} if something was removed. */
    boolean deleteById(long id);

    long count();
}
