package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exception.InvalidRegistrationOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Registration}.
 */
class RegistrationTest {

    /** Timestamp used for registrations. */
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 10, 9, 30);

    /** Event that registrations are made for. */
    private Event event;

    /** Attendee who registers. */
    private Attendee attendee;

    /**
     * Creates a fresh event and attendee before each test.
     *
     * @throws Exception if fixture construction fails
     */
    @BeforeEach
    void setUp() throws Exception {
        event = new Event("E1", "Career Fair", "Meet employers", "Blackburn Center",
                LocalDateTime.of(2027, 2, 1, 10, 0), 10);
        attendee = new Attendee("A1", "Ada", "Lovelace", "ada@howard.edu");
    }

    /**
     * Verifies that canceling changes the status to CANCELED.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("Cancel changes status to CANCELED")
    void cancelChangesStatus() throws Exception {
        Registration r = event.register("R1", attendee, NOW);
        assertTrue(r.isActive());

        r.cancel();

        assertEquals(RegistrationStatus.CANCELED, r.getStatus());
        assertFalse(r.isActive());
        assertEquals(0, event.getActiveRegistrationCount());
    }

    /**
     * Verifies that canceling twice is rejected and the status stays CANCELED.
     *
     * @throws Exception if the first cancel unexpectedly fails
     */
    @Test
    @DisplayName("Canceling twice is rejected")
    void cancelTwiceRejected() throws Exception {
        Registration r = event.register("R1", attendee, NOW);
        r.cancel();

        assertThrows(InvalidRegistrationOperationException.class, r::cancel);
        assertEquals(RegistrationStatus.CANCELED, r.getStatus());
    }

    /**
     * Verifies that equality and hash code are based on the id.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("Equality is based on id")
    void equalityBasedOnId() throws Exception {
        Registration r1 = event.register("R1", attendee, NOW);
        Registration sameId = new Registration("R1", attendee, event, NOW.plusDays(1));
        r1.cancel();
        Registration r2 = event.register("R2", attendee, NOW);

        assertEquals(r1, r1);
        assertEquals(r1, sameId);
        assertEquals(r1.hashCode(), sameId.hashCode());
        assertNotEquals(r1, r2);
        assertNotEquals(r1, null);
    }

    /**
     * Verifies that toString identifies the registration, attendee and event.
     *
     * @throws Exception if registration unexpectedly fails
     */
    @Test
    @DisplayName("toString shows ids and status")
    void toStringIsReadable() throws Exception {
        String text = event.register("R1", attendee, NOW).toString();

        assertTrue(text.contains("R1"));
        assertTrue(text.contains("A1"));
        assertTrue(text.contains("E1"));
        assertTrue(text.contains("ACTIVE"));
    }
}
