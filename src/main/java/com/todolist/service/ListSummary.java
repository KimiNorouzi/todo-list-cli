package com.todolist.service;

import com.todolist.model.ListName;

/** One row of the list overview. */
public record ListSummary(long id, ListName name, long pendingTasks) {
}
