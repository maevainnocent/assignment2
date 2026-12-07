package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for {@link Attendee}.
 */
class AttendeeTest {

    /**
     * Verifies that a valid attendee stores all of its fields.
     *
     * @throws Exception if construction unexpectedly fails
     */
    @Test
    @DisplayName("Constructor stores all fields")
    void constructorStoresFields() throws Exception {
        Attendee attendee = new Attendee("A1", "Ada", "Lovelace", "ada@howard.edu");

        assertEquals("A1", attendee.getId());
        assertEquals("Ada", attendee.getFirstName());
        assertEquals("Lovelace", attendee.getLastName());
        assertEquals("Ada Lovelace", attendee.getFullName());
        assertEquals("ada@howard.edu", attendee.getEmail());
    }

    /**
     * Verifies that surrounding whitespace is trimmed from inputs.
     *
     * @throws Exception if construction unexpectedly fails
     */
    @Test
    @DisplayName("Constructor trims surrounding whitespace")
    void constructorTrimsWhitespace() throws Exception {
        Attendee attendee = new Attendee(" A1 ", " Ada ", " Lovelace ", " ada@howard.edu ");

        assertEquals("A1", attendee.getId());
        assertEquals("Ada", attendee.getFirstName());
        assertEquals("Lovelace", attendee.getLastName());
        assertEquals("ada@howard.edu", attendee.getEmail());
    }

    /**
     * Verifies that a missing or blank id is rejected.
     *
     * @param id the invalid id under test
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Blank id is rejected")
    void blankIdRejected(String id) {
        assertThrows(InvalidInputException.class,
                () -> new Attendee(id, "Ada", "Lovelace", "ada@howard.edu"));
    }

    /**
     * Verifies that blank first and last names are rejected.
     */
    @Test
    @DisplayName("Blank names are rejected")
    void blankNamesRejected() {
        assertThrows(InvalidInputException.class,
                () -> new Attendee("A1", " ", "Lovelace", "ada@howard.edu"));
        assertThrows(InvalidInputException.class,
                () -> new Attendee("A1", "Ada", null, "ada@howard.edu"));
    }

    /**
     * Verifies that malformed email addresses are rejected.
     *
     * @param email the invalid email under test
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ada", "ada@", "@howard.edu", "ada@howard", "ada lovelace@howard.edu", "a@@howard.edu"})
    @DisplayName("Malformed email is rejected")
    void malformedEmailRejected(String email) {
        InvalidInputException ex = assertThrows(InvalidInputException.class,
                () -> new Attendee("A1", "Ada", "Lovelace", email));
        assertTrue(ex.getMessage().toLowerCase().contains("email"));
    }

    /**
     * Verifies that equality and hash code are based on the id only.
     *
     * @throws Exception if construction unexpectedly fails
     */
    @Test
    @DisplayName("Equality is based on id")
    void equalityBasedOnId() throws Exception {
        Attendee a = new Attendee("A1", "Ada", "Lovelace", "ada@howard.edu");
        Attendee sameId = new Attendee("A1", "Other", "Person", "other@howard.edu");
        Attendee differentId = new Attendee("A2", "Ada", "Lovelace", "ada@howard.edu");

        assertEquals(a, a);
        assertEquals(a, sameId);
        assertEquals(a.hashCode(), sameId.hashCode());
        assertNotEquals(a, differentId);
        assertNotEquals(a, null);
        assertNotEquals(a, "A1");
    }

    /**
     * Verifies that toString includes the identifying information.
     *
     * @throws Exception if construction unexpectedly fails
     */
    @Test
    @DisplayName("toString includes id, name and email")
    void toStringIsReadable() throws Exception {
        String text = new Attendee("A1", "Ada", "Lovelace", "ada@howard.edu").toString();

        assertTrue(text.contains("A1"));
        assertTrue(text.contains("Ada Lovelace"));
        assertTrue(text.contains("ada@howard.edu"));
    }
}
