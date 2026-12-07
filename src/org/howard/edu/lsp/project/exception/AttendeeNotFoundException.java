package org.howard.edu.lsp.project.exception;

/**
 * Thrown when no attendee exists with the requested identifier.
 */
public class AttendeeNotFoundException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public AttendeeNotFoundException(String message) {
        super(message);
    }
}
