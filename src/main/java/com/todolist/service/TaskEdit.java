package com.todolist.service;

import com.todolist.model.DeadlineChange;
import com.todolist.model.Priority;

import java.util.Objects;

/** The requested changes of one edit. A null title or priority means "keep the present value". */
public record TaskEdit(String title, Priority priority, DeadlineChange deadline) {

    public TaskEdit {
        Objects.requireNonNull(deadline, "deadline");
    }
}
