package org.howard.edu.lsp.project.model;

/**
 * Abstraction for any domain object that can be uniquely identified by a
 * string identifier. Repositories use this interface to store and look up
 * objects without needing to know their concrete type.
 */
public interface Identifiable {

    /**
     * Returns the unique identifier of this object.
     *
     * @return the unique, non-blank identifier
     */
    String getId();
}
