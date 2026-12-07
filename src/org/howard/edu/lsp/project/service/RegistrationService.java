package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventCapacityExceededException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.exception.InvalidRegistrationOperationException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.howard.edu.lsp.project.repository.Repository;

/**
 * Coordinates registrations between attendees and events: registering,
 * canceling registrations, and answering "who is going to this event?" and
 * "which events is this attendee going to?".
 *
 * <p>The registration rules themselves (status, capacity, duplicates) are
 * enforced by {@link Event#register(String, Attendee, LocalDateTime)}; this
 * service resolves identifiers, assigns registration ids and timestamps, and
 * stores the results.</p>
 */
public class RegistrationService {

    /** Prefix for generated registration identifiers. */
    private static final String REGISTRATION_ID_PREFIX = "REG-";

    /** Used to look up events by id. */
    private final EventService eventService;

    /** Used to look up attendees by id. */
    private final AttendeeService attendeeService;

    /** Where registrations are stored. */
    private final Repository<Registration> registrationRepository;

    /** Source of registration timestamps. */
    private final Clock clock;

    /** Sequence number used to build the next registration identifier. */
    private int nextRegistrationNumber = 1;

    /**
     * Creates a service backed by an in-memory repository and the system clock.
     *
     * @param eventService    service used to look up events
     * @param attendeeService service used to look up attendees
     */
    public RegistrationService(EventService eventService, AttendeeService attendeeService) {
        this(eventService, attendeeService, new InMemoryRepository<>(), Clock.systemDefaultZone());
    }

    /**
     * Creates a service with explicit dependencies.
     *
     * @param eventService           service used to look up events
     * @param attendeeService        service used to look up attendees
     * @param registrationRepository where registrations are stored
     * @param clock                  source of registration timestamps
     * @throws IllegalArgumentException if any argument is null
     */
    public RegistrationService(EventService eventService, AttendeeService attendeeService,
                               Repository<Registration> registrationRepository, Clock clock) {
        if (eventService == null || attendeeService == null
                || registrationRepository == null || clock == null) {
            throw new IllegalArgumentException("Dependencies must not be null.");
        }
        this.eventService = eventService;
        this.attendeeService = attendeeService;
        this.registrationRepository = registrationRepository;
        this.clock = clock;
    }

    /**
     * Registers an attendee for an event. Succeeds only when the attendee
     * exists, the event exists, the event is OPEN, the event is not full, and
     * the attendee is not already registered.
     *
     * @param attendeeId the attendee identifier
     * @param eventId    the event identifier
     * @return the new, active registration
     * @throws AttendeeNotFoundException      if the attendee does not exist
     * @throws EventNotFoundException         if the event does not exist
     * @throws EventNotOpenException          if the event is CLOSED or CANCELED
     * @throws DuplicateRegistrationException if the attendee is already registered
     * @throws EventCapacityExceededException if the event is full
     * @throws InvalidInputException          if an internal value is missing (not expected)
     */
    public Registration register(String attendeeId, String eventId)
            throws AttendeeNotFoundException, EventNotFoundException, EventNotOpenException,
                   DuplicateRegistrationException, EventCapacityExceededException,
                   InvalidInputException {
        Attendee attendee = attendeeService.getAttendee(attendeeId);
        Event event = eventService.getEvent(eventId);
        Registration registration = event.register(
                generateRegistrationId(), attendee, LocalDateTime.now(clock));
        registrationRepository.save(registration);
        return registration;
    }

    /**
     * Cancels a registration, which frees its seat at the event.
     *
     * @param registrationId the registration identifier
     * @return the canceled registration
     * @throws RegistrationNotFoundException         if no registration has this id
     * @throws InvalidRegistrationOperationException if the registration is already canceled
     */
    public Registration cancelRegistration(String registrationId)
            throws RegistrationNotFoundException, InvalidRegistrationOperationException {
        Registration registration = getRegistration(registrationId);
        registration.cancel();
        return registration;
    }

    /**
     * Retrieves a registration by identifier.
     *
     * @param registrationId the registration identifier
     * @return the registration
     * @throws RegistrationNotFoundException if no registration has this id
     */
    public Registration getRegistration(String registrationId) throws RegistrationNotFoundException {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(
                        "No registration exists with id " + registrationId + "."));
    }

    /**
     * Lists the attendees with an active registration for an event.
     *
     * @param eventId the event identifier
     * @return an unmodifiable list of attendees, in registration order
     * @throws EventNotFoundException if the event does not exist
     */
    public List<Attendee> getAttendeesForEvent(String eventId) throws EventNotFoundException {
        return eventService.getEvent(eventId).getRegisteredAttendees();
    }

    /**
     * Lists the events for which an attendee holds an active registration.
     *
     * @param attendeeId the attendee identifier
     * @return an unmodifiable list of events, in registration order
     * @throws AttendeeNotFoundException if the attendee does not exist
     */
    public List<Event> getEventsForAttendee(String attendeeId) throws AttendeeNotFoundException {
        Attendee attendee = attendeeService.getAttendee(attendeeId);
        return registrationRepository.findAll().stream()
                .filter(Registration::isActive)
                .filter(r -> r.getAttendee().equals(attendee))
                .map(Registration::getEvent)
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Builds the next unique registration identifier, e.g. {@code REG-1}.
     *
     * @return a registration identifier not used before by this service
     */
    private String generateRegistrationId() {
        return REGISTRATION_ID_PREFIX + nextRegistrationNumber++;
    }
}
