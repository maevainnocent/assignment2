package org.howard.edu.lsp.project.model;

import java.time.LocalDateTime;
import java.util.Objects;

import org.howard.edu.lsp.project.exception.InvalidRegistrationOperationException;

/**
 * Records one attendee's participation in one event.
 *
 * <p>Registrations can only be created through
 * {@link Event#register(String, Attendee, LocalDateTime)}, which guarantees
 * that every registration passed the event's business rules (status,
 * capacity and duplicate checks). An active registration occupies one seat;
 * canceling it frees that seat because event capacity is always computed from
 * the currently active registrations.</p>
 */
public class Registration implements Identifiable {

    /** Unique registration identifier. */
    private final String id;

    /** The attendee who registered. */
    private final Attendee attendee;

    /** The event the attendee registered for. */
    private final Event event;

    /** When the registration was made. */
    private final LocalDateTime timestamp;

    /** Current status of the registration. */
    private RegistrationStatus status;

    /**
     * Creates a new, active registration. Package-private so that only
     * {@link Event} can create registrations after enforcing its rules.
     *
     * @param id        unique registration identifier
     * @param attendee  the registering attendee
     * @param event     the event being registered for
     * @param timestamp when the registration was made
     */
    Registration(String id, Attendee attendee, Event event, LocalDateTime timestamp) {
        this.id = id;
        this.attendee = attendee;
        this.event = event;
        this.timestamp = timestamp;
        this.status = RegistrationStatus.ACTIVE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the attendee associated with this registration.
     *
     * @return the attendee
     */
    public Attendee getAttendee() {
        return attendee;
    }

    /**
     * Returns the event associated with this registration.
     *
     * @return the event
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Returns the time at which the registration was made.
     *
     * @return the registration timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the current status of the registration.
     *
     * @return the registration status
     */
    public RegistrationStatus getStatus() {
        return status;
    }

    /**
     * Returns whether this registration is currently active.
     *
     * @return true if the status is {@link RegistrationStatus#ACTIVE}
     */
    public boolean isActive() {
        return status == RegistrationStatus.ACTIVE;
    }

    /**
     * Cancels this registration, releasing its seat at the event.
     *
     * @throws InvalidRegistrationOperationException if the registration is already canceled
     */
    public void cancel() throws InvalidRegistrationOperationException {
        if (!isActive()) {
            throw new InvalidRegistrationOperationException(
                    "Registration " + id + " is already canceled.");
        }
        status = RegistrationStatus.CANCELED;
    }

    /**
     * Two registrations are equal when their identifiers are equal.
     *
     * @param other the object to compare with
     * @return true if {@code other} is a registration with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Registration)) {
            return false;
        }
        return id.equals(((Registration) other).id);
    }

    /**
     * Returns a hash code based on the identifier.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable description of this registration.
     *
     * @return a string describing the registration
     */
    @Override
    public String toString() {
        return "Registration[" + id + ", attendee=" + attendee.getId()
                + ", event=" + event.getId() + ", " + status + ", " + timestamp + "]";
    }
}
