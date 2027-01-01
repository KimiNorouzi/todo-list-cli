package com.todolist.model;

/**
 * Value object: a password the user has just chosen, before hashing.
 * It exists only long enough to be checked and hashed; it is never stored.
 */
public record RawPassword(String value) {

    public static final int MIN_LENGTH = 8;

    public RawPassword {
        if (value == null || value.isEmpty()) {
            throw new DomainException("Password is required.");
        }
        if (value.codePointCount(0, value.length()) < MIN_LENGTH) {
            throw new DomainException("Password must be at least " + MIN_LENGTH + " characters.");
        }
    }

    /** Keeps the password out of logs and error messages. */
    @Override
    public String toString() {
        return "********";
    }
}
