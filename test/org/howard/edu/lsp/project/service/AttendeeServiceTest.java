package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateAttendeeException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Attendee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link AttendeeService}.
 */
class AttendeeServiceTest {

    /** The service under test. */
    private AttendeeService service;

    /**
     * Creates a fresh service before each test.
     */
    @BeforeEach
    void setUp() {
        service = new AttendeeService();
    }

    /**
     * Verifies that a created attendee can be retrieved.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("createAttendee stores an attendee that can be retrieved")
    void createAndRetrieve() throws Exception {
        Attendee created = service.createAttendee("A1", "Ada", "Lovelace", "ada@howard.edu");

        Attendee found = service.getAttendee("A1");
        assertSame(created, found);
        assertEquals("Ada", found.getFirstName());
        assertEquals("Lovelace", found.getLastName());
        assertEquals("ada@howard.edu", found.getEmail());
    }

    /**
     * Verifies that duplicate attendee ids are rejected and the original is kept.
     *
     * @throws Exception if the first creation unexpectedly fails
     */
    @Test
    @DisplayName("Duplicate attendee id is rejected")
    void duplicateIdRejected() throws Exception {
        service.createAttendee("A1", "Ada", "Lovelace", "ada@howard.edu");

        assertThrows(DuplicateAttendeeException.class,
                () -> service.createAttendee("A1", "Grace", "Hopper", "grace@howard.edu"));
        assertEquals("Ada", service.getAttendee("A1").getFirstName());
        assertEquals(1, service.getAllAttendees().size());
    }

    /**
     * Verifies that invalid input does not create an attendee.
     */
    @Test
    @DisplayName("Invalid input is rejected and nothing is stored")
    void invalidInputRejected() {
        assertThrows(InvalidInputException.class,
                () -> service.createAttendee("A1", "Ada", "Lovelace", "not-an-email"));
        assertThrows(InvalidInputException.class,
                () -> service.createAttendee("A1", "", "Lovelace", "ada@howard.edu"));
        assertTrue(service.getAllAttendees().isEmpty());
    }

    /**
     * Verifies that retrieving an unknown attendee fails.
     */
    @Test
    @DisplayName("getAttendee with unknown id throws AttendeeNotFoundException")
    void getUnknownAttendee() {
        AttendeeNotFoundException ex = assertThrows(AttendeeNotFoundException.class,
                () -> service.getAttendee("NOPE"));
        assertTrue(ex.getMessage().contains("NOPE"));
    }

    /**
     * Verifies that getAllAttendees lists attendees in creation order.
     *
     * @throws Exception if a valid operation unexpectedly fails
     */
    @Test
    @DisplayName("getAllAttendees lists attendees in creation order")
    void getAllAttendees() throws Exception {
        Attendee a1 = service.createAttendee("A1", "Ada", "Lovelace", "ada@howard.edu");
        Attendee a2 = service.createAttendee("A2", "Grace", "Hopper", "grace@howard.edu");

        assertEquals(List.of(a1, a2), service.getAllAttendees());
    }

    /**
     * Verifies that a null repository is rejected.
     */
    @Test
    @DisplayName("Null repository is rejected")
    void nullRepositoryRejected() {
        assertThrows(IllegalArgumentException.class, () -> new AttendeeService(null));
    }
}
