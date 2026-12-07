package org.howard.edu.lsp.project.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventCapacityExceededException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.InvalidEventOperationException;
import org.howard.edu.lsp.project.exception.InvalidInputException;

/**
 * A university-sponsored activity that attendees may register to attend.
 *
 * <p>The event owns its registrations and is the single place where the
 * registration business rules are enforced:</p>
 * <ul>
 *   <li>only {@link EventStatus#OPEN} events accept registrations;</li>
 *   <li>an attendee may hold at most one active registration per event;</li>
 *   <li>the number of active registrations never exceeds the capacity.</li>
 * </ul>
 * <p>Because seats in use are always computed from the active registrations,
 * canceling a registration automatically makes its seat available again.</p>
 */
public class Event implements Identifiable {

    /** Unique event identifier. */
    private final String id;

    /** Event name. */
    private String name;

    /** Event description. */
    private String description;

    /** Where the event takes place. */
    private String location;

    /** When the event takes place. */
    private LocalDateTime dateTime;

    /** Maximum number of active registrations allowed. */
    private int capacity;

    /** Current lifecycle status. */
    private EventStatus status;

    /** Every registration ever made for this event, active or canceled. */
    private final List<Registration> registrations = new ArrayList<>();

    /**
     * Creates a new event with status {@link EventStatus#OPEN}.
     *
     * @param id          unique event identifier
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum number of attendees (at least 1)
     * @throws InvalidInputException if any value is missing or the capacity is less than 1
     */
    public Event(String id, String name, String description, String location,
                 LocalDateTime dateTime, int capacity) throws InvalidInputException {
        this.id = Validation.requireText(id, "Event id");
        this.name = Validation.requireText(name, "Event name");
        this.description = Validation.requireText(description, "Event description");
        this.location = Validation.requireText(location, "Event location");
        this.dateTime = Validation.requireNonNull(dateTime, "Event date and time");
        this.capacity = Validation.requirePositiveCapacity(capacity);
        this.status = EventStatus.OPEN;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the event name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the event description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the event location.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns the event date and time.
     *
     * @return the date and time
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Returns the maximum number of attendees.
     *
     * @return the capacity
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Returns the current event status.
     *
     * @return the status
     */
    public EventStatus getStatus() {
        return status;
    }

    /**
     * Returns the number of seats currently taken by active registrations.
     *
     * @return the number of active registrations
     */
    public int getActiveRegistrationCount() {
        return (int) registrations.stream().filter(Registration::isActive).count();
    }

    /**
     * Returns the number of seats still available.
     *
     * @return capacity minus active registrations
     */
    public int getAvailableSeats() {
        return capacity - getActiveRegistrationCount();
    }

    /**
     * Returns whether every seat is taken.
     *
     * @return true if no seats are available
     */
    public boolean isFull() {
        return getAvailableSeats() <= 0;
    }

    /**
     * Returns whether the given attendee holds an active registration for this event.
     *
     * @param attendeeId the attendee identifier
     * @return true if an active registration exists for that attendee
     */
    public boolean isRegistered(String attendeeId) {
        return registrations.stream()
                .anyMatch(r -> r.isActive() && r.getAttendee().getId().equals(attendeeId));
    }

    /**
     * Returns every registration ever made for this event, including canceled ones.
     *
     * @return an unmodifiable view of the registrations
     */
    public List<Registration> getRegistrations() {
        return Collections.unmodifiableList(registrations);
    }

    /**
     * Returns the attendees who currently hold an active registration, in
     * registration order.
     *
     * @return an unmodifiable list of registered attendees
     */
    public List<Attendee> getRegisteredAttendees() {
        return registrations.stream()
                .filter(Registration::isActive)
                .map(Registration::getAttendee)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Registers an attendee for this event after enforcing the business rules.
     *
     * @param registrationId unique identifier for the new registration
     * @param attendee       the attendee who is registering
     * @param timestamp      when the registration is made
     * @return the new, active registration
     * @throws InvalidInputException          if any argument is missing
     * @throws EventNotOpenException          if the event is CLOSED or CANCELED
     * @throws DuplicateRegistrationException if the attendee is already registered
     * @throws EventCapacityExceededException if the event is full
     */
    public Registration register(String registrationId, Attendee attendee, LocalDateTime timestamp)
            throws InvalidInputException, EventNotOpenException,
                   DuplicateRegistrationException, EventCapacityExceededException {
        Validation.requireText(registrationId, "Registration id");
        Validation.requireNonNull(attendee, "Attendee");
        Validation.requireNonNull(timestamp, "Registration timestamp");

        if (status != EventStatus.OPEN) {
            throw new EventNotOpenException(
                    "Event " + id + " is " + status + " and is not accepting registrations.");
        }
        if (isRegistered(attendee.getId())) {
            throw new DuplicateRegistrationException(
                    "Attendee " + attendee.getId() + " is already registered for event " + id + ".");
        }
        if (isFull()) {
            throw new EventCapacityExceededException(
                    "Event " + id + " has reached its capacity of " + capacity + ".");
        }

        Registration registration = new Registration(registrationId, attendee, this, timestamp);
        registrations.add(registration);
        return registration;
    }

    /**
     * Updates the event's details. Updates are only allowed before the event
     * takes place and while the event is not canceled.
     *
     * @param newName        new event name
     * @param newDescription new event description
     * @param newLocation    new event location
     * @param newDateTime    new event date and time
     * @param newCapacity    new capacity; may not be lower than the current
     *                       number of active registrations
     * @param now            the current date and time
     * @throws InvalidInputException          if any value is missing or the capacity is less than 1
     * @throws InvalidEventOperationException if the event is canceled, has already
     *                                        started, or the new capacity is too small
     */
    public void updateDetails(String newName, String newDescription, String newLocation,
                              LocalDateTime newDateTime, int newCapacity, LocalDateTime now)
            throws InvalidInputException, InvalidEventOperationException {
        Validation.requireNonNull(now, "Current date and time");
        if (status == EventStatus.CANCELED) {
            throw new InvalidEventOperationException("Event " + id + " is canceled and cannot be modified.");
        }
        if (!now.isBefore(dateTime)) {
            throw new InvalidEventOperationException(
                    "Event " + id + " can only be modified before its date of " + dateTime + ".");
        }

        // Validate every value before changing anything so a failed update leaves the event untouched.
        String validName = Validation.requireText(newName, "Event name");
        String validDescription = Validation.requireText(newDescription, "Event description");
        String validLocation = Validation.requireText(newLocation, "Event location");
        LocalDateTime validDateTime = Validation.requireNonNull(newDateTime, "Event date and time");
        int validCapacity = Validation.requirePositiveCapacity(newCapacity);
        if (validCapacity < getActiveRegistrationCount()) {
            throw new InvalidEventOperationException("Capacity " + validCapacity
                    + " is less than the " + getActiveRegistrationCount() + " active registrations.");
        }

        this.name = validName;
        this.description = validDescription;
        this.location = validLocation;
        this.dateTime = validDateTime;
        this.capacity = validCapacity;
    }

    /**
     * Closes the event so that it no longer accepts registrations.
     * Existing registrations are kept.
     *
     * @throws InvalidEventOperationException if the event is not OPEN
     */
    public void close() throws InvalidEventOperationException {
        if (status != EventStatus.OPEN) {
            throw new InvalidEventOperationException(
                    "Only an OPEN event can be closed; event " + id + " is " + status + ".");
        }
        status = EventStatus.CLOSED;
    }

    /**
     * Cancels the event so that it no longer accepts registrations.
     *
     * @throws InvalidEventOperationException if the event is already canceled
     */
    public void cancel() throws InvalidEventOperationException {
        if (status == EventStatus.CANCELED) {
            throw new InvalidEventOperationException("Event " + id + " is already canceled.");
        }
        status = EventStatus.CANCELED;
    }

    /**
     * Two events are equal when their identifiers are equal.
     *
     * @param other the object to compare with
     * @return true if {@code other} is an event with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Event)) {
            return false;
        }
        return id.equals(((Event) other).id);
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
     * Returns a readable description of this event.
     *
     * @return a string describing the event
     */
    @Override
    public String toString() {
        return "Event[" + id + ", " + name + ", " + location + ", " + dateTime + ", "
                + status + ", " + getActiveRegistrationCount() + "/" + capacity + "]";
    }
}
