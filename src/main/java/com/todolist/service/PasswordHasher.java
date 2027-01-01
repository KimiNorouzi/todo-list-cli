package com.todolist.service;

import com.todolist.model.PasswordHash;
import com.todolist.model.RawPassword;

/** What the account service needs from password hashing, without naming an algorithm. */
public interface PasswordHasher {

    PasswordHash hash(RawPassword password);

    /** @return true only if the typed text is the password behind this hash */
    boolean matches(String typedPassword, PasswordHash hash);
}
