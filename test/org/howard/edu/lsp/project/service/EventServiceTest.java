package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.howard.edu.lsp.project.exception.DuplicateEventException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.InvalidEventOperationException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.EventStatus;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link EventService}. A fixed clock pins "now" to
 * 2026-12-01 10:00 UTC so time-dependent rules are deterministic.
 */
class EventServiceTest {

    /** The fixed "current" time used by the service. */
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 0);

    /** A date in the future relative to {@link #NOW}. */
    private static final LocalDateTime FUTURE = LocalDateTime.of(2027, 2, 15, 18, 0);

    /** A date in the past relative to {@link #NOW}. */
    private static final LocalDateTime PAST = LocalDateTime.of(2026, 11, 1, 18, 0);

    /** The service under test. */
    private EventService service;

    /**
     * Creates a service with a fixed clock before each test.
     */
    @BeforeEach
    void setUp() {
        Clock fixed = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        service = new EventService(new InMemoryRepository<>(), fixed);
    }

    /**
     * Convenience method that creates a standard future event.
     *
     * @param id the event id
     * @return the created event
     * @throws Exception if creation fails
     */
    private Event createFutureEvent(String id) throws Exception {
        return service.createEvent(id, "Yardfest", "Homecoming festival", "The Yard", FUTURE, 100);
    }

    /**
     * Verifies that a created event is OPEN and retrievable.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("createEvent stores an OPEN event that can be retrieved")
    void createAndRetrieve() throws Exception {
        Event created = createFutureEvent("E1");

        assertEquals(EventStatus.OPEN, created.getStatus());
        assertSame(created, service.getEvent("E1"));
        assertEquals("Yardfest", service.getEvent("E1").getName());
        assertEquals(100, service.getEvent("E1").getCapacity());
    }

    /**
     * Verifies that duplicate event ids are rejected and the original is kept.
     *
     * @throws Exception if the first creation unexpectedly fails
     */
    @Test
    @DisplayName("Duplicate event id is rejected")
    void duplicateIdRejected() throws Exception {
        createFutureEvent("E1");

        assertThrows(DuplicateEventException.class,
                () -> service.createEvent("E1", "Other", "Other", "Other", FUTURE, 5));
        assertThrows(DuplicateEventException.class,
                () -> service.createEvent(" E1 ", "Other", "Other", "Other", FUTURE, 5));
        assertEquals("Yardfest", service.getEvent("E1").getName());
        assertEquals(1, service.getAllEvents().size());
    }

    /**
     * Verifies that invalid input does not create an event.
     */
    @Test
    @DisplayName("Invalid input is rejected and nothing is stored")
    void invalidInputRejected() {
        assertThrows(InvalidInputException.class,
                () -> service.createEvent("E1", "Name", "Desc", "Loc", FUTURE, 0));
        assertThrows(InvalidInputException.class,
                () -> service.createEvent("", "Name", "Desc", "Loc", FUTURE, 5));
        assertTrue(service.getAllEvents().isEmpty());
    }

    /**
     * Verifies that retrieving an unknown event fails.
     */
    @Test
    @DisplayName("getEvent with unknown id throws EventNotFoundException")
    void getUnknownEvent() {
        assertThrows(EventNotFoundException.class, () -> service.getEvent("NOPE"));
        assertThrows(EventNotFoundException.class, () -> service.getEvent(null));
    }

    /**
     * Verifies that getAllEvents lists events in creation order.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("getAllEvents lists events in creation order")
    void getAllEvents() throws Exception {
        Event e1 = createFutureEvent("E1");
        Event e2 = createFutureEvent("E2");

        assertEquals(List.of(e1, e2), service.getAllEvents());
    }

    /**
     * Verifies that an event can be modified before its date.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("updateEvent modifies a future event")
    void updateFutureEvent() throws Exception {
        createFutureEvent("E1");

        Event updated = service.updateEvent("E1", "Yardfest 2027", "Bigger", "Greene Stadium",
                FUTURE.plusDays(1), 500);

        assertEquals("Yardfest 2027", updated.getName());
        assertEquals("Bigger", service.getEvent("E1").getDescription());
        assertEquals("Greene Stadium", service.getEvent("E1").getLocation());
        assertEquals(FUTURE.plusDays(1), service.getEvent("E1").getDateTime());
        assertEquals(500, service.getEvent("E1").getCapacity());
    }

    /**
     * Verifies that an event whose date has passed cannot be modified.
     *
     * @throws Exception if creation unexpectedly fails
     */
    @Test
    @DisplayName("updateEvent rejects an event whose date has passed")
    void updatePastEventRejected() throws Exception {
        service.createEvent("OLD", "Past Event", "Done", "Founders Library", PAST, 10);

        assertThrows(InvalidEventOperationException.class,
                () -> service.updateEvent("OLD", "New", "New", "New", FUTURE, 10));
        assertEquals("Past Event", service.getEvent("OLD").getName());
    }

    /**
     * Verifies that an event happening exactly now cannot be modified.
     *
     * @throws Exception if creation unexpectedly fails
     */
    @Test
    @DisplayName("updateEvent rejects an event starting right now (boundary)")
    void updateEventStartingNowRejected() throws Exception {
        service.createEvent("NOW", "Now Event", "Now", "Here", NOW, 10);

        assertThrows(InvalidEventOperationException.class,
                () -> service.updateEvent("NOW", "New", "New", "New", FUTURE, 10));
    }

    /**
     * Verifies that updating an unknown event fails.
     */
    @Test
    @DisplayName("updateEvent with unknown id throws EventNotFoundException")
    void updateUnknownEvent() {
        assertThrows(EventNotFoundException.class,
                () -> service.updateEvent("NOPE", "N", "D", "L", FUTURE, 5));
    }

    /**
     * Verifies that closing an event sets status to CLOSED.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("closeEvent sets status to CLOSED")
    void closeEvent() throws Exception {
        createFutureEvent("E1");

        Event closed = service.closeEvent("E1");

        assertEquals(EventStatus.CLOSED, closed.getStatus());
        assertEquals(EventStatus.CLOSED, service.getEvent("E1").getStatus());
    }

    /**
     * Verifies closing errors: unknown id and invalid state.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("closeEvent rejects unknown or non-OPEN events")
    void closeEventErrors() throws Exception {
        assertThrows(EventNotFoundException.class, () -> service.closeEvent("NOPE"));

        createFutureEvent("E1");
        service.cancelEvent("E1");
        assertThrows(InvalidEventOperationException.class, () -> service.closeEvent("E1"));
        assertEquals(EventStatus.CANCELED, service.getEvent("E1").getStatus());
    }

    /**
     * Verifies that canceling an event sets status to CANCELED.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("cancelEvent sets status to CANCELED")
    void cancelEvent() throws Exception {
        createFutureEvent("E1");

        Event canceled = service.cancelEvent("E1");

        assertEquals(EventStatus.CANCELED, canceled.getStatus());
        assertEquals(EventStatus.CANCELED, service.getEvent("E1").getStatus());
    }

    /**
     * Verifies canceling errors: unknown id and already canceled.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("cancelEvent rejects unknown or already canceled events")
    void cancelEventErrors() throws Exception {
        assertThrows(EventNotFoundException.class, () -> service.cancelEvent("NOPE"));

        createFutureEvent("E1");
        service.cancelEvent("E1");
        assertThrows(InvalidEventOperationException.class, () -> service.cancelEvent("E1"));
    }

    /**
     * Verifies that the default constructor produces a working service.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("Default constructor produces a working service")
    void defaultConstructor() throws Exception {
        EventService defaultService = new EventService();
        defaultService.createEvent("E1", "N", "D", "L", LocalDateTime.now().plusYears(1), 1);

        assertEquals("N", defaultService.getEvent("E1").getName());
    }

    /**
     * Verifies that null dependencies are rejected.
     */
    @Test
    @DisplayName("Null dependencies are rejected")
    void nullDependenciesRejected() {
        Clock clock = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC);
        assertThrows(IllegalArgumentException.class, () -> new EventService(null, clock));
        assertThrows(IllegalArgumentException.class, () -> new EventService(new InMemoryRepository<>(), null));
    }
}
