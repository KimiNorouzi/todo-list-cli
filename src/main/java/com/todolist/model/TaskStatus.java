package com.todolist.model;

public enum TaskStatus {
    PENDING("Pending"),
    DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
