package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration would exceed the event's maximum capacity.
 */
public class EventCapacityExceededException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public EventCapacityExceededException(String message) {
        super(message);
    }
}
