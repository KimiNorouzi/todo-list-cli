package com.todolist.service;

import com.todolist.model.User;

import java.util.Objects;
import java.util.Optional;

/** Remembers who is signed in while the program runs. */
public final class Session implements CurrentUser {

    private User user;

    public void open(User signedInUser) {
        this.user = Objects.requireNonNull(signedInUser, "signedInUser");
    }

    public void close() {
        this.user = null;
    }

    public Optional<User> user() {
        return Optional.ofNullable(user);
    }

    @Override
    public long requireId() {
        return user().orElseThrow(NotLoggedInException::new).getId();
    }
}
