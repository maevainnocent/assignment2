package org.howard.edu.lsp.project.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Identifiable;

/**
 * A {@link Repository} that keeps objects in memory, preserving insertion order.
 *
 * @param <T> the type of object stored
 */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    /** Stored objects keyed by identifier; LinkedHashMap keeps insertion order. */
    private final Map<String, T> items = new LinkedHashMap<>();

    /**
     * Creates an empty repository.
     */
    public InMemoryRepository() {
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if {@code item} is null
     */
    @Override
    public void save(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot save a null item.");
        }
        items.put(item.getId(), item);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(id == null ? null : items.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsById(String id) {
        return id != null && items.containsKey(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<T> findAll() {
        return List.copyOf(items.values());
    }
}
