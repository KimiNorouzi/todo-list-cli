package com.todolist.service;

import com.todolist.model.DomainException;

/** The operation needs a signed-in user. */
public class NotLoggedInException extends DomainException {

    public NotLoggedInException() {
        super("Please log in first.");
    }
}
