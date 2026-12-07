package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a required value is missing or malformed, such as a blank name,
 * an invalid email address, or a capacity less than one.
 */
public class InvalidInputException extends EventSystemException {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    public InvalidInputException(String message) {
        super(message);
    }
}
