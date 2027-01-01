package com.todolist.repository;

import com.todolist.model.TodoList;

import java.util.List;
import java.util.Optional;

/**
 * Storage contract for lists.
 *
 * <p>Every method may throw {@link DataAccessException} when the storage itself fails.
 * An empty result means the search was completed and nothing matched.
 */
public interface TodoListRepository {

    /** @return a positive id that this repository has never returned before */
    long nextId();

    /**
     * Stores the list, replacing any stored list with the same id. Other lists are unchanged.
     *
     * @param list the list to store, not null
     */
    void save(TodoList list);

    /** @return the list with this id, or empty if it does not exist. Ownership is not checked here. */
    Optional<TodoList> findById(long id);

    /** @return all lists of this user in ascending id order; an empty list if there are none, never null */
    List<TodoList> findByOwnerId(long ownerId);

    /**
     * Removes the list with this id. Whether the list may be deleted is decided by the caller.
     *
     * @return true if a list was removed, false if the id did not exist
     */
    boolean deleteById(long id);
}
