package com.todolist.model;

/** Value object: the title of a task, 1 to 80 characters after stripping. */
public record TaskTitle(String value) {

    public static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = TextRules.requireLength(value, MAX_LENGTH, "Task title");
    }

    @Override
    public String toString() {
        return value;
    }
}
