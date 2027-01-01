package com.todolist.model;

/** Value object: a user name without leading or trailing spaces. */
public record Username(String value) {

    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new DomainException("Username is required.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
