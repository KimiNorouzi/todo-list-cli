package com.todolist.service;

import com.todolist.model.Task;
import com.todolist.model.TodoList;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.TodoListRepository;

/** The single place for the rule "users reach only their own lists and tasks". */
public final class OwnershipGuard {

    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public OwnershipGuard(TodoListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public TodoList requireList(long listId) {
        long userId = currentUser.requireId();
        return lists.findById(listId)
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(NotFoundException::new);
    }

    public Task requireTask(long taskId) {
        currentUser.requireId();
        Task task = tasks.findById(taskId).orElseThrow(NotFoundException::new);
        requireList(task.getListId());
        return task;
    }
}
