package com.todolist.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Value object: the last day for doing a task.
 * The "today or later" rule holds at the moment the deadline is set. As days go by the same
 * deadline may fall into the past, and that is what makes a task overdue.
 */
public final class Deadline {

    private final LocalDate date;

    private Deadline(LocalDate date) {
        this.date = date;
    }

    public static Deadline of(LocalDate date, LocalDate today) {
        Objects.requireNonNull(date, "date");
        if (date.isBefore(today)) {
            throw new DomainException("Deadline must be today or later.");
        }
        return new Deadline(date);
    }

    public LocalDate date() {
        return date;
    }

    public boolean hasPassed(LocalDate today) {
        return date.isBefore(today);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline that && date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return date.toString();
    }
}
