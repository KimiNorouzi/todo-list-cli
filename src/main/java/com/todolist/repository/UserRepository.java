package com.todolist.repository;

import com.todolist.model.User;
import com.todolist.model.Username;

import java.util.Optional;

/**
 * Storage contract for users.
 *
 * <p>Every method may throw {@link DataAccessException} when the storage itself fails.
 * An empty result means the search was completed and nothing matched.
 */
public interface UserRepository {

    /** @return a positive id that this repository has never returned before */
    long nextId();

    /**
     * Stores the user, replacing any stored user with the same id. Other users are unchanged.
     *
     * @param user the user to store, not null
     */
    void save(User user);

    /**
     * @param username the exact name to look for, not null
     * @return the user with this name, or empty if no user has it
     */
    Optional<User> findByUsername(Username username);
}
