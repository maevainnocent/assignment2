package org.howard.edu.lsp.project.model;

import java.util.Objects;

import org.howard.edu.lsp.project.exception.InvalidInputException;

/**
 * An individual who is eligible to register for university events.
 * Attendees are immutable once created; two attendees are equal when they
 * share the same identifier.
 */
public class Attendee implements Identifiable {

    /** Unique attendee identifier. */
    private final String id;

    /** The attendee's first name. */
    private final String firstName;

    /** The attendee's last name. */
    private final String lastName;

    /** The attendee's email address. */
    private final String email;

    /**
     * Creates a new attendee.
     *
     * @param id        unique attendee identifier
     * @param firstName first name
     * @param lastName  last name
     * @param email     email address in the form name@domain.tld
     * @throws InvalidInputException if any value is blank or the email is malformed
     */
    public Attendee(String id, String firstName, String lastName, String email)
            throws InvalidInputException {
        this.id = Validation.requireText(id, "Attendee id");
        this.firstName = Validation.requireText(firstName, "First name");
        this.lastName = Validation.requireText(lastName, "Last name");
        this.email = Validation.requireEmail(email);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the attendee's first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the attendee's last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the attendee's full name ("First Last").
     *
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the attendee's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Two attendees are equal when their identifiers are equal.
     *
     * @param other the object to compare with
     * @return true if {@code other} is an attendee with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Attendee)) {
            return false;
        }
        return id.equals(((Attendee) other).id);
    }

    /**
     * Returns a hash code based on the identifier.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable description of this attendee.
     *
     * @return a string such as {@code Attendee[A1, Ada Lovelace, ada@howard.edu]}
     */
    @Override
    public String toString() {
        return "Attendee[" + id + ", " + getFullName() + ", " + email + "]";
    }
}
