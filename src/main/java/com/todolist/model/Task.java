package com.todolist.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Entity: a piece of work inside one list. It guards its own editing and status rules. */
public final class Task {

    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private Deadline deadline; // null means "no deadline"
    private TaskStatus status;

    /** A new task always starts as pending. */
    public Task(long id, long listId, TaskTitle title, Priority priority, Deadline deadline) {
        this.id = id;
        this.listId = listId;
        this.title = Objects.requireNonNull(title, "title");
        this.priority = Objects.requireNonNull(priority, "priority");
        this.deadline = deadline;
        this.status = TaskStatus.PENDING;
    }

    private Task(Task other) {
        this.id = other.id;
        this.listId = other.listId;
        this.title = other.title;
        this.priority = other.priority;
        this.deadline = other.deadline;
        this.status = other.status;
    }

    /** An independent copy, so that storage never shares a mutable object with its callers. */
    public Task copy() {
        return new Task(this);
    }

    /** Replaces the editable values together. A done task is left untouched. */
    public void edit(TaskTitle newTitle, Priority newPriority, Deadline newDeadline) {
        requireEditable();
        Objects.requireNonNull(newTitle, "newTitle");
        Objects.requireNonNull(newPriority, "newPriority");
        this.title = newTitle;
        this.priority = newPriority;
        this.deadline = newDeadline;
    }

    public void requireEditable() {
        if (!isPending()) {
            throw new DomainException("Only a pending task can be edited.");
        }
    }

    public void changeStatus(TaskStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus");
        if (newStatus == status) {
            throw new DomainException("Task is already " + status.label() + ".");
        }
        this.status = newStatus;
    }

    public boolean isPending() {
        return status == TaskStatus.PENDING;
    }

    public boolean isOverdue(LocalDate today) {
        return isPending() && deadline != null && deadline.hasPassed(today);
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<Deadline> getDeadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Task that && id == that.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
