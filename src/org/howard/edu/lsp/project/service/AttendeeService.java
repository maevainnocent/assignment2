package org.howard.edu.lsp.project.service;

import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateAttendeeException;
import org.howard.edu.lsp.project.exception.InvalidInputException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.repository.InMemoryRepository;
import org.howard.edu.lsp.project.repository.Repository;

/**
 * Manages attendee records: creating and retrieving attendees. Attendee
 * identifiers are guaranteed to be unique.
 */
public class AttendeeService {

    /** Where attendees are stored. */
    private final Repository<Attendee> attendeeRepository;

    /**
     * Creates a service backed by an in-memory repository.
     */
    public AttendeeService() {
        this(new InMemoryRepository<>());
    }

    /**
     * Creates a service backed by the given repository.
     *
     * @param attendeeRepository where attendees are stored
     * @throws IllegalArgumentException if the repository is null
     */
    public AttendeeService(Repository<Attendee> attendeeRepository) {
        if (attendeeRepository == null) {
            throw new IllegalArgumentException("Repository must not be null.");
        }
        this.attendeeRepository = attendeeRepository;
    }

    /**
     * Creates a new attendee record.
     *
     * @param id        unique attendee identifier
     * @param firstName first name
     * @param lastName  last name
     * @param email     email address
     * @return the new attendee
     * @throws InvalidInputException      if any value is blank or the email is malformed
     * @throws DuplicateAttendeeException if an attendee with this id already exists
     */
    public Attendee createAttendee(String id, String firstName, String lastName, String email)
            throws InvalidInputException, DuplicateAttendeeException {
        Attendee attendee = new Attendee(id, firstName, lastName, email);
        if (attendeeRepository.existsById(attendee.getId())) {
            throw new DuplicateAttendeeException(
                    "An attendee with id " + attendee.getId() + " already exists.");
        }
        attendeeRepository.save(attendee);
        return attendee;
    }

    /**
     * Retrieves an attendee by identifier.
     *
     * @param id the attendee identifier
     * @return the attendee
     * @throws AttendeeNotFoundException if no attendee has this id
     */
    public Attendee getAttendee(String id) throws AttendeeNotFoundException {
        return attendeeRepository.findById(id)
                .orElseThrow(() -> new AttendeeNotFoundException("No attendee exists with id " + id + "."));
    }

    /**
     * Returns every attendee in the order they were created.
     *
     * @return an unmodifiable list of attendees
     */
    public List<Attendee> getAllAttendees() {
        return attendeeRepository.findAll();
    }
}
