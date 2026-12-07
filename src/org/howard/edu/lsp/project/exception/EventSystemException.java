package org.howard.edu.lsp.project.exception;

/**
 * Base class for every exception raised by the Event Registration System
 * when an operation is invalid. Callers that do not care about the specific
 * reason can catch this single type.
 */
public abstract class EventSystemException extends Exception {

    /** Serialization version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a description of what went wrong.
     *
     * @param message the detail message
     */
    protected EventSystemException(String message) {
        super(message);
    }
}
