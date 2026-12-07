package org.howard.edu.lsp.project.repository;

import java.util.List;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Identifiable;

/**
 * Storage abstraction for domain objects keyed by their identifier.
 *
 * <p>The services depend only on this interface, so the in-memory
 * implementation used today could be replaced by a database-backed one
 * (for example, a cloud-hosted SQL database) without changing any business
 * logic.</p>
 *
 * @param <T> the type of object stored
 */
public interface Repository<T extends Identifiable> {

    /**
     * Stores an object, replacing any existing object with the same id.
     *
     * @param item the object to store
     */
    void save(T item);

    /**
     * Looks up an object by its identifier.
     *
     * @param id the identifier to look up
     * @return the object, or an empty Optional if none exists
     */
    Optional<T> findById(String id);

    /**
     * Returns whether an object with the given identifier is stored.
     *
     * @param id the identifier to check
     * @return true if an object with that id exists
     */
    boolean existsById(String id);

    /**
     * Returns every stored object.
     *
     * @return an unmodifiable list of all objects, in insertion order
     */
    List<T> findAll();
}
