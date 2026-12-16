package com.hometutors.repository.inmemory;

import com.hometutors.domain.Identifiable;
import com.hometutors.repository.CrudRepository;
import com.hometutors.util.IdGenerator;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Shared in-memory storage for all repositories.
 *
 * <p>Writes are {@code synchronized} on the repository instance, so a subclass's
 * constraint check and the write that follows it form one atomic step
 * (no other write can slip in between). Reads use the {@link ConcurrentHashMap}
 * without locking and return unmodifiable lists of immutable records, so callers
 * can never change stored state by accident.
 *
 * @param <T> the stored entity type
 */
public abstract class InMemoryCrudRepository<T extends Identifiable> implements CrudRepository<T> {

    private static final Comparator<Identifiable> BY_ID = Comparator.comparingLong(Identifiable::id);

    private final Map<Long, T> store = new ConcurrentHashMap<>();
    private final IdGenerator idGenerator = new IdGenerator();

    @Override
    public long nextId() {
        return idGenerator.next();
    }

    @Override
    public final synchronized T save(T entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        checkConstraints(entity);
        store.put(entity.id(), entity);
        idGenerator.advancePast(entity.id());
        return entity;
    }

    @Override
    public Optional<T> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return findWhere(entity -> true);
    }

    @Override
    public boolean existsById(long id) {
        return store.containsKey(id);
    }

    @Override
    public final synchronized boolean deleteById(long id) {
        return store.remove(id) != null;
    }

    @Override
    public long count() {
        return store.size();
    }

    /**
     * Hook for uniqueness and integrity rules, like a database constraint.
     * Runs while the write lock is held; throw to reject the save.
     */
    protected void checkConstraints(T entity) {
        // No constraints by default.
    }

    /** Returns matching entities ordered by id, as an unmodifiable list. */
    protected final List<T> findWhere(Predicate<? super T> condition) {
        return store.values().stream()
                .filter(condition)
                .sorted(BY_ID)
                .toList();
    }

    protected final boolean anyMatch(Predicate<? super T> condition) {
        return store.values().stream().anyMatch(condition);
    }
}
