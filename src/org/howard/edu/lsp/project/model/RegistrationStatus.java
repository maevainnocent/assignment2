package org.howard.edu.lsp.project.model;

/**
 * The lifecycle states of a {@link Registration}.
 */
public enum RegistrationStatus {

    /** The registration is in effect and occupies one seat at the event. */
    ACTIVE,

    /** The registration was canceled and no longer occupies a seat. */
    CANCELED
}
