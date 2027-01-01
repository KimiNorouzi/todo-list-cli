package com.todolist.service;

import com.todolist.model.ListName;
import com.todolist.model.Task;

/** One row of the overdue report: a task together with the name of its list. */
public record OverdueTask(Task task, ListName listName) {
}
