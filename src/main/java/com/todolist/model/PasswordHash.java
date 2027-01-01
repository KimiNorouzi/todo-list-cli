package com.todolist.model;

/** Value object: the only form in which a password is stored. */
public record PasswordHash(String value) {

    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new DomainException("Password hash is required.");
        }
    }

    @Override
    public String toString() {
        return "[hash]";
    }
}
