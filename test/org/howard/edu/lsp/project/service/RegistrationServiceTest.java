package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventCapacityExceededException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.EventSystemException;
import org.howard.edu.lsp.project.exception.InvalidRegistrationOperationException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.model.RegistrationStatus;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Unit and integration tests for {@link RegistrationService}, covering every
 * registration business rule and the attendee/event queries.
 */
class RegistrationServiceTest {

    /** The fixed "current" time used for registration timestamps. */
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    /** Date of the test events. */
    private static final LocalDateTime EVENT_DATE = LocalDateTime.of(2027, 2, 15, 18, 0);

    /** Event service shared with the registration service. */
    private EventService eventService;

    /** Attendee service shared with the registration service. */
    private AttendeeService attendeeService;

    /** The service under test. */
    private RegistrationService service;

    /**
     * Builds the services and sample data: events E1 (capacity 2) and
     * E2 (capacity 50), attendees A1, A2 and A3.
     *
     * @throws Exception if fixture construction fails
     */
    @BeforeEach
    void setUp() throws Exception {
        Clock fixed = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        eventService = new EventService(new InMemoryRepository<>(), fixed);
        attendeeService = new AttendeeService();
        service = new RegistrationService(eventService, attendeeService, new InMemoryRepository<>(), fixed);

        eventService.createEvent("E1", "Hackathon", "24-hour hackathon", "Lab 1", EVENT_DATE, 2);
        eventService.createEvent("E2", "Career Fair", "Meet employers", "Blackburn Center", EVENT_DATE, 50);
        attendeeService.createAttendee("A1", "Ada", "Lovelace", "ada@howard.edu");
        attendeeService.createAttendee("A2", "Grace", "Hopper", "grace@howard.edu");
        attendeeService.createAttendee("A3", "Alan", "Turing", "alan@howard.edu");
    }

    /**
     * Tests for {@link RegistrationService#register(String, String)}.
     */
    @Nested
    @DisplayName("register")
    class Register {

        /**
         * Verifies a successful registration and its recorded data.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Valid registration is ACTIVE, timestamped and retrievable")
        void validRegistration() throws Exception {
            Registration r = service.register("A1", "E1");

            assertEquals(RegistrationStatus.ACTIVE, r.getStatus());
            assertEquals(NOW, r.getTimestamp());
            assertEquals("A1", r.getAttendee().getId());
            assertEquals("E1", r.getEvent().getId());
            assertSame(r, service.getRegistration(r.getId()));
            assertEquals(1, eventService.getEvent("E1").getActiveRegistrationCount());
        }

        /**
         * Verifies that every registration receives a unique id.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Each registration gets a unique id")
        void uniqueIds() throws Exception {
            Registration r1 = service.register("A1", "E1");
            Registration r2 = service.register("A2", "E1");
            Registration r3 = service.register("A1", "E2");

            assertNotEquals(r1.getId(), r2.getId());
            assertNotEquals(r2.getId(), r3.getId());
            assertNotEquals(r1.getId(), r3.getId());
        }

        /**
         * Verifies that an unknown attendee cannot register.
         */
        @Test
        @DisplayName("Unknown attendee is rejected")
        void unknownAttendee() {
            assertThrows(AttendeeNotFoundException.class, () -> service.register("NOPE", "E1"));
        }

        /**
         * Verifies that registration for an unknown event fails.
         */
        @Test
        @DisplayName("Unknown event is rejected")
        void unknownEvent() {
            assertThrows(EventNotFoundException.class, () -> service.register("A1", "NOPE"));
        }

        /**
         * Verifies that a CLOSED event accepts no new registrations.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("CLOSED event accepts no new registrations")
        void closedEvent() throws Exception {
            service.register("A1", "E1");
            eventService.closeEvent("E1");

            assertThrows(EventNotOpenException.class, () -> service.register("A2", "E1"));
            assertEquals(List.of(attendeeService.getAttendee("A1")), service.getAttendeesForEvent("E1"));
        }

        /**
         * Verifies that a CANCELED event accepts no new registrations.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("CANCELED event accepts no new registrations")
        void canceledEvent() throws Exception {
            eventService.cancelEvent("E1");

            assertThrows(EventNotOpenException.class, () -> service.register("A1", "E1"));
            assertTrue(service.getAttendeesForEvent("E1").isEmpty());
        }

        /**
         * Verifies that an attendee cannot register twice for the same event.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Attendee cannot register twice for the same event")
        void duplicate() throws Exception {
            service.register("A1", "E1");

            assertThrows(DuplicateRegistrationException.class, () -> service.register("A1", "E1"));
            assertEquals(1, service.getAttendeesForEvent("E1").size());
        }

        /**
         * Verifies that the same attendee can register for different events.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Attendee can register for multiple different events")
        void multipleEvents() throws Exception {
            service.register("A1", "E1");
            service.register("A1", "E2");

            assertEquals(2, service.getEventsForAttendee("A1").size());
        }

        /**
         * Verifies that capacity is never exceeded.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Capacity is never exceeded")
        void capacity() throws Exception {
            service.register("A1", "E1");
            service.register("A2", "E1");

            assertThrows(EventCapacityExceededException.class, () -> service.register("A3", "E1"));
            assertEquals(2, service.getAttendeesForEvent("E1").size());
            assertTrue(service.getEventsForAttendee("A3").isEmpty());
        }

        /**
         * Verifies that every registration failure is catchable as the common base type.
         */
        @Test
        @DisplayName("All failures share the EventSystemException base type")
        void commonBaseException() {
            EventSystemException ex = assertThrows(EventSystemException.class,
                    () -> service.register("A1", "NOPE"));
            assertInstanceOf(EventNotFoundException.class, ex);
        }
    }

    /**
     * Tests for {@link RegistrationService#cancelRegistration(String)}.
     */
    @Nested
    @DisplayName("cancelRegistration")
    class CancelRegistration {

        /**
         * Verifies that canceling sets the status to CANCELED.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Canceling sets status to CANCELED")
        void cancel() throws Exception {
            Registration r = service.register("A1", "E1");

            Registration canceled = service.cancelRegistration(r.getId());

            assertSame(r, canceled);
            assertEquals(RegistrationStatus.CANCELED, service.getRegistration(r.getId()).getStatus());
        }

        /**
         * Verifies that canceling frees a seat that another attendee can take.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Canceling makes capacity available again")
        void cancelFreesCapacity() throws Exception {
            Registration r1 = service.register("A1", "E1");
            service.register("A2", "E1");
            assertThrows(EventCapacityExceededException.class, () -> service.register("A3", "E1"));

            service.cancelRegistration(r1.getId());
            Registration r3 = service.register("A3", "E1");

            assertTrue(r3.isActive());
            assertEquals(2, eventService.getEvent("E1").getActiveRegistrationCount());
            assertEquals(List.of(attendeeService.getAttendee("A2"), attendeeService.getAttendee("A3")),
                    service.getAttendeesForEvent("E1"));
        }

        /**
         * Verifies that an attendee may re-register after canceling.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Attendee may re-register after canceling")
        void reRegister() throws Exception {
            Registration first = service.register("A1", "E1");
            service.cancelRegistration(first.getId());

            Registration second = service.register("A1", "E1");

            assertNotEquals(first.getId(), second.getId());
            assertTrue(second.isActive());
            assertFalse(first.isActive());
        }

        /**
         * Verifies that a registration for a CLOSED event can still be canceled.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Registration for a CLOSED event can still be canceled")
        void cancelOnClosedEvent() throws Exception {
            Registration r = service.register("A1", "E1");
            eventService.closeEvent("E1");

            service.cancelRegistration(r.getId());

            assertTrue(service.getAttendeesForEvent("E1").isEmpty());
        }

        /**
         * Verifies that canceling an unknown registration fails.
         */
        @Test
        @DisplayName("Unknown registration id is rejected")
        void unknownRegistration() {
            assertThrows(RegistrationNotFoundException.class, () -> service.cancelRegistration("NOPE"));
            assertThrows(RegistrationNotFoundException.class, () -> service.getRegistration("NOPE"));
        }

        /**
         * Verifies that canceling twice is rejected.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Canceling twice is rejected")
        void cancelTwice() throws Exception {
            Registration r = service.register("A1", "E1");
            service.cancelRegistration(r.getId());

            assertThrows(InvalidRegistrationOperationException.class,
                    () -> service.cancelRegistration(r.getId()));
        }
    }

    /**
     * Tests for the attendee and event list queries.
     */
    @Nested
    @DisplayName("Queries")
    class Queries {

        /**
         * Verifies the attendees of an event, in registration order.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("getAttendeesForEvent lists active attendees in order")
        void attendeesForEvent() throws Exception {
            service.register("A2", "E2");
            service.register("A1", "E2");
            Registration r3 = service.register("A3", "E2");
            service.cancelRegistration(r3.getId());

            List<Attendee> attendees = service.getAttendeesForEvent("E2");

            assertEquals(List.of(attendeeService.getAttendee("A2"), attendeeService.getAttendee("A1")),
                    attendees);
        }

        /**
         * Verifies that an event with no registrations returns an empty list.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("getAttendeesForEvent is empty for an event with no registrations")
        void attendeesForEmptyEvent() throws Exception {
            assertTrue(service.getAttendeesForEvent("E1").isEmpty());
        }

        /**
         * Verifies that querying an unknown event fails.
         */
        @Test
        @DisplayName("getAttendeesForEvent rejects an unknown event")
        void attendeesForUnknownEvent() {
            assertThrows(EventNotFoundException.class, () -> service.getAttendeesForEvent("NOPE"));
        }

        /**
         * Verifies the events of an attendee, excluding canceled registrations.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("getEventsForAttendee lists only active registrations")
        void eventsForAttendee() throws Exception {
            Registration r1 = service.register("A1", "E1");
            service.register("A1", "E2");
            service.register("A2", "E1");
            service.cancelRegistration(r1.getId());

            List<Event> events = service.getEventsForAttendee("A1");

            assertEquals(List.of(eventService.getEvent("E2")), events);
            assertEquals(List.of(eventService.getEvent("E1")), service.getEventsForAttendee("A2"));
        }

        /**
         * Verifies that an attendee with no registrations returns an empty list.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("getEventsForAttendee is empty for an attendee with no registrations")
        void eventsForUnregisteredAttendee() throws Exception {
            assertTrue(service.getEventsForAttendee("A3").isEmpty());
        }

        /**
         * Verifies that querying an unknown attendee fails.
         */
        @Test
        @DisplayName("getEventsForAttendee rejects an unknown attendee")
        void eventsForUnknownAttendee() {
            assertThrows(AttendeeNotFoundException.class, () -> service.getEventsForAttendee("NOPE"));
        }

        /**
         * Verifies that query results cannot be modified by callers.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Query results are read-only")
        void resultsAreReadOnly() throws Exception {
            service.register("A1", "E1");

            assertThrows(UnsupportedOperationException.class,
                    () -> service.getAttendeesForEvent("E1").clear());
            assertThrows(UnsupportedOperationException.class,
                    () -> service.getEventsForAttendee("A1").clear());
        }
    }

    /**
     * Verifies that the two-argument constructor produces a working service.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("Convenience constructor produces a working service")
    void convenienceConstructor() throws Exception {
        RegistrationService simple = new RegistrationService(eventService, attendeeService);

        Registration r = simple.register("A1", "E2");

        assertTrue(r.isActive());
        assertSame(r, simple.getRegistration(r.getId()));
    }

    /**
     * Verifies that null dependencies are rejected.
     */
    @Test
    @DisplayName("Null dependencies are rejected")
    void nullDependenciesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new RegistrationService(null, attendeeService));
        assertThrows(IllegalArgumentException.class, () -> new RegistrationService(eventService, null));
        assertThrows(IllegalArgumentException.class, () -> new RegistrationService(
                eventService, attendeeService, null, Clock.systemUTC()));
        assertThrows(IllegalArgumentException.class, () -> new RegistrationService(
                eventService, attendeeService, new InMemoryRepository<>(), null));
    }
}
