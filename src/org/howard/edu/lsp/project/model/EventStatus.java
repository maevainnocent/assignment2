package org.howard.edu.lsp.project.model;

/**
 * The lifecycle states of an {@link Event}.
 */
public enum EventStatus {

    /** The event is accepting new registrations. */
    OPEN,

    /** The event is no longer accepting new registrations. */
    CLOSED,

    /** The event has been canceled and will not take place. */
    CANCELED
}
