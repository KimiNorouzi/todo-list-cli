package com.todolist.service;

import com.todolist.model.DomainException;
import com.todolist.model.ListName;
import com.todolist.model.Task;
import com.todolist.model.TodoList;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.TodoListRepository;

import java.util.List;

/** Stories 4 to 6: creating, showing and deleting lists. */
public final class TodoListService {

    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;
    private final OwnershipGuard guard;

    public TodoListService(TodoListRepository lists, TaskRepository tasks,
                           CurrentUser currentUser, OwnershipGuard guard) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.guard = guard;
    }

    public TodoList create(String name) {
        long userId = currentUser.requireId();
        ListName listName = new ListName(name);
        if (lists.findByOwnerId(userId).stream().anyMatch(list -> list.getName().equals(listName))) {
            throw new DomainException("You already have a list with this name.");
        }
        TodoList list = new TodoList(lists.nextId(), userId, listName);
        lists.save(list);
        return list;
    }

    /** The remaining count is calculated on every call, so it can never be out of date. */
    public List<ListSummary> getSummaries() {
        return lists.findByOwnerId(currentUser.requireId()).stream()
                .map(list -> new ListSummary(list.getId(), list.getName(), countPending(list.getId())))
                .toList();
    }

    public void delete(long listId) {
        guard.requireList(listId);
        if (!tasks.findByListId(listId).isEmpty()) {
            throw new DomainException("Only an empty list can be deleted. This list still has tasks.");
        }
        lists.deleteById(listId);
    }

    private long countPending(long listId) {
        return tasks.findByListId(listId).stream().filter(Task::isPending).count();
    }
}
