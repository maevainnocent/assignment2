package org.howard.edu.lsp.project.model;

import java.util.regex.Pattern;

import org.howard.edu.lsp.project.exception.InvalidInputException;

/**
 * Package-private helper that centralizes the input checks shared by the
 * domain classes, so each rule is written once.
 */
final class Validation {

    /** Simple pattern for an email address: text@text.text with no spaces. */
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Private constructor; this class only exposes static helpers.
     */
    private Validation() {
    }

    /**
     * Verifies that a text value is present and not blank.
     *
     * @param value     the value to check
     * @param fieldName the name of the field, used in the error message
     * @return the value with leading and trailing whitespace removed
     * @throws InvalidInputException if the value is null or blank
     */
    static String requireText(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    /**
     * Verifies that an object reference is not null.
     *
     * @param <T>       the type of the value
     * @param value     the value to check
     * @param fieldName the name of the field, used in the error message
     * @return the same value
     * @throws InvalidInputException if the value is null
     */
    static <T> T requireNonNull(T value, String fieldName) throws InvalidInputException {
        if (value == null) {
            throw new InvalidInputException(fieldName + " must not be null.");
        }
        return value;
    }

    /**
     * Verifies that a value is a well-formed email address.
     *
     * @param email the email address to check
     * @return the trimmed email address
     * @throws InvalidInputException if the email is blank or malformed
     */
    static String requireEmail(String email) throws InvalidInputException {
        String trimmed = requireText(email, "Email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidInputException("Email is not a valid address: " + trimmed);
        }
        return trimmed;
    }

    /**
     * Verifies that a capacity is at least one attendee.
     *
     * @param capacity the capacity to check
     * @return the same capacity
     * @throws InvalidInputException if the capacity is less than one
     */
    static int requirePositiveCapacity(int capacity) throws InvalidInputException {
        if (capacity < 1) {
            throw new InvalidInputException("Capacity must be at least 1 but was " + capacity + ".");
        }
        return capacity;
    }
}
