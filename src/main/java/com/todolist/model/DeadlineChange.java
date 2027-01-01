package com.todolist.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * What an edit does to the deadline of a task. Each kind of change knows its own result,
 * so the service needs no flag and no branching.
 */
public interface DeadlineChange {

    /**
     * @param current the present deadline, or null if there is none
     * @param today   the date used for the "today or later" rule
     * @return the resulting deadline, or null for "no deadline"
     * @throws DomainException if a new date breaks the rule
     */
    Deadline applyTo(Deadline current, LocalDate today);

    static DeadlineChange keep() {
        return (current, today) -> current;
    }

    static DeadlineChange remove() {
        return (current, today) -> null;
    }

    static DeadlineChange setTo(LocalDate date) {
        Objects.requireNonNull(date, "date");
        return (current, today) -> Deadline.of(date, today);
    }
}
