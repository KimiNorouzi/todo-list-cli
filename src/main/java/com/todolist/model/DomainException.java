package com.todolist.model;

/** A request that the rules of the domain reject. The message is safe to show to the user. */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
