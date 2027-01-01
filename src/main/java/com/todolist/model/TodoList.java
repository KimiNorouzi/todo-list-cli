package com.todolist.model;

import java.util.Objects;

/** Entity: a named list that belongs to exactly one user. */
public final class TodoList {

    private final long id;
    private final long ownerId;
    private final ListName name;

    public TodoList(long id, long ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = Objects.requireNonNull(name, "name");
    }

    public long getId() {
        return id;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public ListName getName() {
        return name;
    }

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TodoList that && id == that.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
