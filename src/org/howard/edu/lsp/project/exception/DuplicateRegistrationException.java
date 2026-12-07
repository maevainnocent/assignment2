package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an attendee tries to register for an event for which they already
 * hold an active registration.
 */
public class DuplicateRegistrationException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
