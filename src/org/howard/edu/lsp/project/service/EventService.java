package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.exception.DuplicateEventException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.InvalidEventOperationException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.howard.edu.lsp.project.repository.Repository;

/**
 * Manages the event catalog: creating, retrieving, updating, closing and
 * canceling events. Event identifiers are guaranteed to be unique.
 */
public class EventService {

    /** Where events are stored. */
    private final Repository<Event> eventRepository;

    /** Source of the current time, used to decide whether an event can still be modified. */
    private final Clock clock;

    /**
     * Creates a service backed by an in-memory repository and the system clock.
     */
    public EventService() {
        this(new InMemoryRepository<>(), Clock.systemDefaultZone());
    }

    /**
     * Creates a service with the given repository and clock. Supplying a fixed
     * clock makes time-dependent behavior testable.
     *
     * @param eventRepository where events are stored
     * @param clock           source of the current time
     * @throws IllegalArgumentException if either argument is null
     */
    public EventService(Repository<Event> eventRepository, Clock clock) {
        if (eventRepository == null || clock == null) {
            throw new IllegalArgumentException("Repository and clock must not be null.");
        }
        this.eventRepository = eventRepository;
        this.clock = clock;
    }

    /**
     * Creates a new OPEN event.
     *
     * @param id          unique event identifier
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum number of attendees (at least 1)
     * @return the new event
     * @throws InvalidInputException   if any value is missing or the capacity is less than 1
     * @throws DuplicateEventException if an event with this id already exists
     */
    public Event createEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int capacity)
            throws InvalidInputException, DuplicateEventException {
        Event event = new Event(id, name, description, location, dateTime, capacity);
        if (eventRepository.existsById(event.getId())) {
            throw new DuplicateEventException("An event with id " + event.getId() + " already exists.");
        }
        eventRepository.save(event);
        return event;
    }

    /**
     * Retrieves an event by its identifier.
     *
     * @param id the event identifier
     * @return the event
     * @throws EventNotFoundException if no event has this id
     */
    public Event getEvent(String id) throws EventNotFoundException {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("No event exists with id " + id + "."));
    }

    /**
     * Returns every event in the order they were created.
     *
     * @return an unmodifiable list of events
     */
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    /**
     * Modifies an event's information. Allowed only before the event date and
     * while the event is not canceled.
     *
     * @param id          the identifier of the event to modify
     * @param name        new event name
     * @param description new event description
     * @param location    new event location
     * @param dateTime    new event date and time
     * @param capacity    new capacity; may not be lower than the active registrations
     * @return the updated event
     * @throws EventNotFoundException         if no event has this id
     * @throws InvalidInputException          if any value is missing or the capacity is less than 1
     * @throws InvalidEventOperationException if the event is canceled, already started,
     *                                        or the new capacity is too small
     */
    public Event updateEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int capacity)
            throws EventNotFoundException, InvalidInputException, InvalidEventOperationException {
        Event event = getEvent(id);
        event.updateDetails(name, description, location, dateTime, capacity, LocalDateTime.now(clock));
        return event;
    }

    /**
     * Closes an event so that it accepts no further registrations.
     *
     * @param id the event identifier
     * @return the closed event
     * @throws EventNotFoundException         if no event has this id
     * @throws InvalidEventOperationException if the event is not OPEN
     */
    public Event closeEvent(String id) throws EventNotFoundException, InvalidEventOperationException {
        Event event = getEvent(id);
        event.close();
        return event;
    }

    /**
     * Cancels an event so that it accepts no further registrations.
     *
     * @param id the event identifier
     * @return the canceled event
     * @throws EventNotFoundException         if no event has this id
     * @throws InvalidEventOperationException if the event is already canceled
     */
    public Event cancelEvent(String id) throws EventNotFoundException, InvalidEventOperationException {
        Event event = getEvent(id);
        event.cancel();
        return event;
    }
}
