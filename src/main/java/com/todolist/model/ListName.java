package com.todolist.model;

/** Value object: the name of a list, 1 to 40 characters after stripping. */
public record ListName(String value) {

    public static final int MAX_LENGTH = 40;

    public ListName {
        value = TextRules.requireLength(value, MAX_LENGTH, "List name");
    }

    @Override
    public String toString() {
        return value;
    }
}
