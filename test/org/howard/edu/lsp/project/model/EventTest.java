package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventCapacityExceededException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.InvalidEventOperationException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for {@link Event}, including the registration business rules
 * that the event enforces.
 */
class EventTest {

    /** Date and time of the event under test. */
    private static final LocalDateTime EVENT_DATE = LocalDateTime.of(2027, 2, 15, 18, 0);

    /** A moment safely before the event. */
    private static final LocalDateTime BEFORE_EVENT = EVENT_DATE.minusDays(10);

    /** The event under test, capacity 2. */
    private Event event;

    /** First test attendee. */
    private Attendee ada;

    /** Second test attendee. */
    private Attendee grace;

    /** Third test attendee. */
    private Attendee alan;

    /**
     * Creates a fresh event and attendees before each test.
     *
     * @throws Exception if fixture construction fails
     */
    @BeforeEach
    void setUp() throws Exception {
        event = new Event("E1", "Homecoming Concert", "Annual concert", "Burr Gymnasium", EVENT_DATE, 2);
        ada = new Attendee("A1", "Ada", "Lovelace", "ada@howard.edu");
        grace = new Attendee("A2", "Grace", "Hopper", "grace@howard.edu");
        alan = new Attendee("A3", "Alan", "Turing", "alan@howard.edu");
    }

    /**
     * Tests for construction and getters.
     */
    @Nested
    @DisplayName("Construction")
    class Construction {

        /**
         * Verifies that a new event stores its fields and starts OPEN and empty.
         */
        @Test
        @DisplayName("New event stores fields and is OPEN with no registrations")
        void newEventState() {
            assertEquals("E1", event.getId());
            assertEquals("Homecoming Concert", event.getName());
            assertEquals("Annual concert", event.getDescription());
            assertEquals("Burr Gymnasium", event.getLocation());
            assertEquals(EVENT_DATE, event.getDateTime());
            assertEquals(2, event.getCapacity());
            assertEquals(EventStatus.OPEN, event.getStatus());
            assertEquals(0, event.getActiveRegistrationCount());
            assertEquals(2, event.getAvailableSeats());
            assertFalse(event.isFull());
            assertTrue(event.getRegistrations().isEmpty());
            assertTrue(event.getRegisteredAttendees().isEmpty());
        }

        /**
         * Verifies that the minimum capacity of 1 is accepted.
         *
         * @throws Exception if construction unexpectedly fails
         */
        @Test
        @DisplayName("Capacity of 1 is accepted (boundary)")
        void capacityOfOneAccepted() throws Exception {
            Event small = new Event("E2", "Office Hours", "1:1", "Douglass Hall", EVENT_DATE, 1);
            assertEquals(1, small.getCapacity());
        }

        /**
         * Verifies that capacities below 1 are rejected.
         *
         * @param capacity the invalid capacity under test
         */
        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        @DisplayName("Capacity below 1 is rejected")
        void capacityBelowOneRejected(int capacity) {
            assertThrows(InvalidInputException.class,
                    () -> new Event("E2", "Name", "Desc", "Loc", EVENT_DATE, capacity));
        }

        /**
         * Verifies that each required field is validated.
         */
        @Test
        @DisplayName("Missing required fields are rejected")
        void missingFieldsRejected() {
            assertThrows(InvalidInputException.class, () -> new Event(null, "N", "D", "L", EVENT_DATE, 5));
            assertThrows(InvalidInputException.class, () -> new Event("E2", "", "D", "L", EVENT_DATE, 5));
            assertThrows(InvalidInputException.class, () -> new Event("E2", "N", " ", "L", EVENT_DATE, 5));
            assertThrows(InvalidInputException.class, () -> new Event("E2", "N", "D", null, EVENT_DATE, 5));
            assertThrows(InvalidInputException.class, () -> new Event("E2", "N", "D", "L", null, 5));
        }
    }

    /**
     * Tests for {@link Event#register(String, Attendee, LocalDateTime)}.
     */
    @Nested
    @DisplayName("Registration rules")
    class RegistrationRules {

        /**
         * Verifies that a successful registration is ACTIVE and takes a seat.
         *
         * @throws Exception if registration unexpectedly fails
         */
        @Test
        @DisplayName("Registering takes a seat and returns an ACTIVE registration")
        void registerTakesSeat() throws Exception {
            Registration r = event.register("R1", ada, BEFORE_EVENT);

            assertEquals("R1", r.getId());
            assertSame(ada, r.getAttendee());
            assertSame(event, r.getEvent());
            assertEquals(BEFORE_EVENT, r.getTimestamp());
            assertEquals(RegistrationStatus.ACTIVE, r.getStatus());
            assertEquals(1, event.getActiveRegistrationCount());
            assertEquals(1, event.getAvailableSeats());
            assertTrue(event.isRegistered("A1"));
            assertEquals(List.of(ada), event.getRegisteredAttendees());
        }

        /**
         * Verifies that the event can be filled exactly to capacity and no further.
         *
         * @throws Exception if a valid registration unexpectedly fails
         */
        @Test
        @DisplayName("Capacity is never exceeded (boundary)")
        void capacityNeverExceeded() throws Exception {
            event.register("R1", ada, BEFORE_EVENT);
            event.register("R2", grace, BEFORE_EVENT);

            assertTrue(event.isFull());
            assertEquals(0, event.getAvailableSeats());
            assertThrows(EventCapacityExceededException.class,
                    () -> event.register("R3", alan, BEFORE_EVENT));
            assertEquals(2, event.getActiveRegistrationCount());
            assertFalse(event.isRegistered("A3"));
        }

        /**
         * Verifies that the same attendee cannot register twice.
         *
         * @throws Exception if the first registration unexpectedly fails
         */
        @Test
        @DisplayName("Duplicate registration is rejected")
        void duplicateRejected() throws Exception {
            event.register("R1", ada, BEFORE_EVENT);

            assertThrows(DuplicateRegistrationException.class,
                    () -> event.register("R2", ada, BEFORE_EVENT));
            assertEquals(1, event.getActiveRegistrationCount());
        }

        /**
         * Verifies that a duplicate is reported even when the event is full.
         *
         * @throws Exception if a valid registration unexpectedly fails
         */
        @Test
        @DisplayName("Duplicate is reported before capacity when both apply")
        void duplicateCheckedBeforeCapacity() throws Exception {
            event.register("R1", ada, BEFORE_EVENT);
            event.register("R2", grace, BEFORE_EVENT);

            assertThrows(DuplicateRegistrationException.class,
                    () -> event.register("R3", ada, BEFORE_EVENT));
        }

        /**
         * Verifies that canceling a registration frees a seat for someone else.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Canceling a registration makes capacity available again")
        void cancelFreesSeat() throws Exception {
            Registration r1 = event.register("R1", ada, BEFORE_EVENT);
            event.register("R2", grace, BEFORE_EVENT);
            assertTrue(event.isFull());

            r1.cancel();

            assertFalse(event.isFull());
            assertEquals(1, event.getAvailableSeats());
            assertFalse(event.isRegistered("A1"));
            Registration r3 = event.register("R3", alan, BEFORE_EVENT);
            assertTrue(r3.isActive());
            assertEquals(List.of(grace, alan), event.getRegisteredAttendees());
            assertEquals(3, event.getRegistrations().size());
        }

        /**
         * Verifies that an attendee may re-register after canceling.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Attendee may re-register after canceling")
        void reRegisterAfterCancel() throws Exception {
            event.register("R1", ada, BEFORE_EVENT).cancel();

            Registration again = event.register("R2", ada, BEFORE_EVENT);

            assertTrue(again.isActive());
            assertTrue(event.isRegistered("A1"));
            assertEquals(1, event.getActiveRegistrationCount());
        }

        /**
         * Verifies that a CLOSED event rejects registrations.
         *
         * @throws Exception if closing unexpectedly fails
         */
        @Test
        @DisplayName("CLOSED event rejects registrations")
        void closedEventRejects() throws Exception {
            event.close();

            assertThrows(EventNotOpenException.class, () -> event.register("R1", ada, BEFORE_EVENT));
            assertEquals(0, event.getActiveRegistrationCount());
        }

        /**
         * Verifies that a CANCELED event rejects registrations.
         *
         * @throws Exception if canceling unexpectedly fails
         */
        @Test
        @DisplayName("CANCELED event rejects registrations")
        void canceledEventRejects() throws Exception {
            event.cancel();

            assertThrows(EventNotOpenException.class, () -> event.register("R1", ada, BEFORE_EVENT));
        }

        /**
         * Verifies that null arguments are rejected.
         */
        @Test
        @DisplayName("Missing registration arguments are rejected")
        void missingArgumentsRejected() {
            assertThrows(InvalidInputException.class, () -> event.register(" ", ada, BEFORE_EVENT));
            assertThrows(InvalidInputException.class, () -> event.register("R1", null, BEFORE_EVENT));
            assertThrows(InvalidInputException.class, () -> event.register("R1", ada, null));
        }

        /**
         * Verifies that the returned registration list cannot be modified.
         *
         * @throws Exception if registration unexpectedly fails
         */
        @Test
        @DisplayName("Registration and attendee lists are read-only")
        void listsAreReadOnly() throws Exception {
            event.register("R1", ada, BEFORE_EVENT);

            assertThrows(UnsupportedOperationException.class, () -> event.getRegistrations().clear());
            assertThrows(UnsupportedOperationException.class, () -> event.getRegisteredAttendees().clear());
        }
    }

    /**
     * Tests for {@link Event#updateDetails}.
     */
    @Nested
    @DisplayName("Updating details")
    class Updating {

        /**
         * Verifies that all details can be changed before the event.
         *
         * @throws Exception if the update unexpectedly fails
         */
        @Test
        @DisplayName("Details can be changed before the event date")
        void updateBeforeEvent() throws Exception {
            LocalDateTime newDate = EVENT_DATE.plusDays(1);
            event.updateDetails("New Name", "New Desc", "Cramton Auditorium", newDate, 10, BEFORE_EVENT);

            assertEquals("New Name", event.getName());
            assertEquals("New Desc", event.getDescription());
            assertEquals("Cramton Auditorium", event.getLocation());
            assertEquals(newDate, event.getDateTime());
            assertEquals(10, event.getCapacity());
            assertEquals("E1", event.getId());
        }

        /**
         * Verifies that an update one minute before the event is accepted.
         *
         * @throws Exception if the update unexpectedly fails
         */
        @Test
        @DisplayName("Update one minute before the event is accepted (boundary)")
        void updateJustBeforeEvent() throws Exception {
            event.updateDetails("N", "D", "L", EVENT_DATE, 3, EVENT_DATE.minusMinutes(1));
            assertEquals(3, event.getCapacity());
        }

        /**
         * Verifies that updates at or after the event time are rejected.
         */
        @Test
        @DisplayName("Update at or after the event date is rejected (boundary)")
        void updateOnOrAfterEventRejected() {
            assertThrows(InvalidEventOperationException.class,
                    () -> event.updateDetails("N", "D", "L", EVENT_DATE, 3, EVENT_DATE));
            assertThrows(InvalidEventOperationException.class,
                    () -> event.updateDetails("N", "D", "L", EVENT_DATE, 3, EVENT_DATE.plusDays(1)));
            assertEquals("Homecoming Concert", event.getName());
        }

        /**
         * Verifies that a canceled event cannot be modified.
         *
         * @throws Exception if canceling unexpectedly fails
         */
        @Test
        @DisplayName("Canceled event cannot be modified")
        void canceledEventCannotBeModified() throws Exception {
            event.cancel();
            assertThrows(InvalidEventOperationException.class,
                    () -> event.updateDetails("N", "D", "L", EVENT_DATE, 3, BEFORE_EVENT));
        }

        /**
         * Verifies that a CLOSED event can still be modified before its date.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Closed event can still be modified before its date")
        void closedEventCanBeModified() throws Exception {
            event.close();
            event.updateDetails("Renamed", "D", "L", EVENT_DATE, 3, BEFORE_EVENT);
            assertEquals("Renamed", event.getName());
            assertEquals(EventStatus.CLOSED, event.getStatus());
        }

        /**
         * Verifies the capacity cannot drop below the active registrations,
         * but may equal it.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Capacity cannot drop below active registrations (boundary)")
        void capacityNotBelowRegistrations() throws Exception {
            event.register("R1", ada, BEFORE_EVENT);
            event.register("R2", grace, BEFORE_EVENT);
            event.updateDetails("N", "D", "L", EVENT_DATE, 5, BEFORE_EVENT);

            assertThrows(InvalidEventOperationException.class,
                    () -> event.updateDetails("N", "D", "L", EVENT_DATE, 1, BEFORE_EVENT));
            assertEquals(5, event.getCapacity());

            event.updateDetails("N", "D", "L", EVENT_DATE, 2, BEFORE_EVENT);
            assertEquals(2, event.getCapacity());
            assertTrue(event.isFull());
        }

        /**
         * Verifies that a failed update leaves every field unchanged.
         */
        @Test
        @DisplayName("Invalid update leaves the event unchanged")
        void invalidUpdateIsAtomic() {
            assertThrows(InvalidInputException.class,
                    () -> event.updateDetails("New Name", "New Desc", "New Loc", EVENT_DATE, 0, BEFORE_EVENT));
            assertThrows(InvalidInputException.class,
                    () -> event.updateDetails("New Name", "", "New Loc", EVENT_DATE, 5, BEFORE_EVENT));
            assertThrows(InvalidInputException.class,
                    () -> event.updateDetails("New Name", "D", "L", null, 5, BEFORE_EVENT));
            assertThrows(InvalidInputException.class,
                    () -> event.updateDetails("New Name", "D", "L", EVENT_DATE, 5, null));

            assertEquals("Homecoming Concert", event.getName());
            assertEquals("Annual concert", event.getDescription());
            assertEquals("Burr Gymnasium", event.getLocation());
            assertEquals(2, event.getCapacity());
        }
    }

    /**
     * Tests for closing and canceling.
     */
    @Nested
    @DisplayName("Status changes")
    class StatusChanges {

        /**
         * Verifies OPEN to CLOSED, keeping existing registrations.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Close moves OPEN to CLOSED and keeps registrations")
        void closeKeepsRegistrations() throws Exception {
            event.register("R1", ada, BEFORE_EVENT);
            event.close();

            assertEquals(EventStatus.CLOSED, event.getStatus());
            assertTrue(event.isRegistered("A1"));
        }

        /**
         * Verifies that only an OPEN event can be closed.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Closing a CLOSED or CANCELED event is rejected")
        void closeOnlyFromOpen() throws Exception {
            event.close();
            assertThrows(InvalidEventOperationException.class, () -> event.close());

            Event other = new Event("E2", "N", "D", "L", EVENT_DATE, 1);
            other.cancel();
            assertThrows(InvalidEventOperationException.class, other::close);
            assertEquals(EventStatus.CANCELED, other.getStatus());
        }

        /**
         * Verifies that OPEN and CLOSED events can be canceled.
         *
         * @throws Exception if a valid operation unexpectedly fails
         */
        @Test
        @DisplayName("Cancel works from OPEN and from CLOSED")
        void cancelFromOpenOrClosed() throws Exception {
            event.cancel();
            assertEquals(EventStatus.CANCELED, event.getStatus());

            Event other = new Event("E2", "N", "D", "L", EVENT_DATE, 1);
            other.close();
            other.cancel();
            assertEquals(EventStatus.CANCELED, other.getStatus());
        }

        /**
         * Verifies that canceling twice is rejected.
         *
         * @throws Exception if the first cancel unexpectedly fails
         */
        @Test
        @DisplayName("Canceling a CANCELED event is rejected")
        void cancelTwiceRejected() throws Exception {
            event.cancel();
            assertThrows(InvalidEventOperationException.class, () -> event.cancel());
        }
    }

    /**
     * Verifies that equality and hash code are based on the id only.
     *
     * @throws Exception if construction unexpectedly fails
     */
    @Test
    @DisplayName("Equality is based on id")
    void equalityBasedOnId() throws Exception {
        Event sameId = new Event("E1", "Other", "Other", "Other", EVENT_DATE.plusDays(3), 50);
        Event differentId = new Event("E2", "Homecoming Concert", "Annual concert", "Burr Gymnasium", EVENT_DATE, 2);

        assertEquals(event, event);
        assertEquals(event, sameId);
        assertEquals(event.hashCode(), sameId.hashCode());
        assertNotEquals(event, differentId);
        assertNotEquals(event, null);
    }

    /**
     * Verifies that toString shows id, status and seat usage.
     *
     * @throws Exception if registration unexpectedly fails
     */
    @Test
    @DisplayName("toString shows id, status and seats")
    void toStringIsReadable() throws Exception {
        event.register("R1", ada, BEFORE_EVENT);
        String text = event.toString();

        assertTrue(text.contains("E1"));
        assertTrue(text.contains("OPEN"));
        assertTrue(text.contains("1/2"));
    }
}
