package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration is attempted for an event that is CLOSED or CANCELED.
 */
public class EventNotOpenException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public EventNotOpenException(String message) {
        super(message);
    }
}
