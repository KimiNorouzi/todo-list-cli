package com.todolist.service;

import com.todolist.model.DomainException;
import com.todolist.model.ListName;
import com.todolist.model.Task;
import com.todolist.model.TodoList;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Creating, showing and deleting lists. */
public class TodoListService {

    private final Map<Long, TodoList> lists;
    private final Map<Long, Task> tasks;
    private final UserService userService;
    private long nextId = 1;

    public TodoListService(Map<Long, TodoList> lists, Map<Long, Task> tasks, UserService userService) {
        this.lists = lists;
        this.tasks = tasks;
        this.userService = userService;
    }

    public TodoList create(String name) {
        long userId = userService.requireUserId();
        ListName listName = new ListName(name);
        for (TodoList list : lists.values()) {
            if (list.isOwnedBy(userId) && list.getName().equals(listName)) {
                throw new DomainException("You already have a list with this name.");
            }
        }
        TodoList list = new TodoList(nextId++, userId, listName);
        lists.put(list.getId(), list);
        return list;
    }

    public List<TodoList> getLists() {
        long userId = userService.requireUserId();
        List<TodoList> result = new ArrayList<>();
        for (TodoList list : lists.values()) {
            if (list.isOwnedBy(userId)) {
                result.add(list);
            }
        }
        return result;
    }

    public long countPending(long listId) {
        long count = 0;
        for (Task task : tasks.values()) {
            if (task.getListId() == listId && task.isPending()) {
                count++;
            }
        }
        return count;
    }

    public void delete(long listId) {
        long userId = userService.requireUserId();
        TodoList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(userId)) {
            throw new DomainException("Item not found.");
        }
        for (Task task : tasks.values()) {
            if (task.getListId() == listId) {
                throw new DomainException("Only an empty list can be deleted. This list still has tasks.");
            }
        }
        lists.remove(listId);
    }
}
