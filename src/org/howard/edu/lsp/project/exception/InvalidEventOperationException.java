package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an event operation is not allowed in the event's current state,
 * for example modifying an event after its date, closing an event that is not
 * OPEN, or canceling an event that is already canceled.
 */
public class InvalidEventOperationException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public InvalidEventOperationException(String message) {
        super(message);
    }
}
