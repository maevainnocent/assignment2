package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an event is created with an identifier that is already in use.
 */
public class DuplicateEventException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public DuplicateEventException(String message) {
        super(message);
    }
}
