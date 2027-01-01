package com.todolist.repository;

import com.todolist.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Storage contract for tasks.
 *
 * <p>Every method may throw {@link DataAccessException} when the storage itself fails.
 * An empty result means the search was completed and nothing matched.
 *
 * <p>Tasks are mutable, so the returned objects are independent copies: a change becomes
 * visible to others only after {@link #save(Task)}.
 */
public interface TaskRepository {

    /** @return a positive id that this repository has never returned before */
    long nextId();

    /**
     * Stores the present state of the task, replacing any stored task with the same id.
     * Other tasks are unchanged.
     *
     * @param task the task to store, not null
     */
    void save(Task task);

    /** @return the task with this id, or empty if it does not exist. Ownership is not checked here. */
    Optional<Task> findById(long id);

    /** @return all tasks of this list in ascending id order; an empty list if there are none, never null */
    List<Task> findByListId(long listId);

    /** @return true if a task was removed, false if the id did not exist */
    boolean deleteById(long id);
}
