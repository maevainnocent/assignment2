package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration operation is not allowed in the registration's
 * current state, for example canceling a registration that is already canceled.
 */
public class InvalidRegistrationOperationException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public InvalidRegistrationOperationException(String message) {
        super(message);
    }
}
