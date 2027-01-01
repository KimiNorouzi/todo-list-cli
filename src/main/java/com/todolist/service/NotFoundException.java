package com.todolist.service;

import com.todolist.model.DomainException;

/** The id does not exist, or belongs to someone else. Both cases look the same on purpose. */
public class NotFoundException extends DomainException {

    public NotFoundException() {
        super("Item not found.");
    }
}
