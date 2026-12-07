package org.howard.edu.lsp.project.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.howard.edu.lsp.project.model.Attendee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link InMemoryRepository}.
 */
class InMemoryRepositoryTest {

    /** The repository under test. */
    private Repository<Attendee> repository;

    /** First stored attendee. */
    private Attendee ada;

    /** Second stored attendee. */
    private Attendee grace;

    /**
     * Creates an empty repository and sample attendees before each test.
     *
     * @throws Exception if fixture construction fails
     */
    @BeforeEach
    void setUp() throws Exception {
        repository = new InMemoryRepository<>();
        ada = new Attendee("A1", "Ada", "Lovelace", "ada@howard.edu");
        grace = new Attendee("A2", "Grace", "Hopper", "grace@howard.edu");
    }

    /**
     * Verifies that a new repository is empty.
     */
    @Test
    @DisplayName("New repository is empty")
    void newRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
        assertFalse(repository.existsById("A1"));
        assertTrue(repository.findById("A1").isEmpty());
    }

    /**
     * Verifies that saved items can be found by id.
     */
    @Test
    @DisplayName("Saved item can be found by id")
    void saveAndFind() {
        repository.save(ada);

        assertTrue(repository.existsById("A1"));
        assertSame(ada, repository.findById("A1").orElseThrow());
    }

    /**
     * Verifies that findAll preserves insertion order.
     */
    @Test
    @DisplayName("findAll returns items in insertion order")
    void findAllPreservesOrder() {
        repository.save(grace);
        repository.save(ada);

        assertEquals(List.of(grace, ada), repository.findAll());
    }

    /**
     * Verifies that findAll returns a snapshot that callers cannot modify.
     */
    @Test
    @DisplayName("findAll result is read-only")
    void findAllIsReadOnly() {
        repository.save(ada);
        List<Attendee> all = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> all.add(grace));
        assertEquals(1, repository.findAll().size());
    }

    /**
     * Verifies that null ids and null items are handled safely.
     */
    @Test
    @DisplayName("Null id lookups are empty and null items are rejected")
    void nullHandling() {
        assertFalse(repository.existsById(null));
        assertTrue(repository.findById(null).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    }
}
