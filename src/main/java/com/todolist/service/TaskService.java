package com.todolist.service;

import com.todolist.model.Deadline;
import com.todolist.model.DomainException;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.model.TaskTitle;
import com.todolist.model.TodoList;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Everything that can be done with tasks, including the overdue report. */
public class TaskService {

    private final Map<Long, TodoList> lists;
    private final Map<Long, Task> tasks;
    private final UserService userService;
    private final Clock clock;
    private long nextId = 1;

    public TaskService(Map<Long, TodoList> lists, Map<Long, Task> tasks, UserService userService, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.userService = userService;
        this.clock = clock;
    }

    public Task add(long listId, String title, Priority priority, LocalDate deadline) {
        requireOwnedList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Deadline taskDeadline = deadline == null ? null : Deadline.of(deadline, LocalDate.now(clock));
        Task task = new Task(nextId++, listId, taskTitle, priority, taskDeadline);
        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        requireOwnedList(listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getListId() == listId) {
                result.add(task);
            }
        }
        return result;
    }

    public Task getTask(long taskId) {
        return requireOwnedTask(taskId);
    }

    /** null title, priority or deadline means "keep"; removeDeadline wins over newDeadline. */
    public Task edit(long taskId, String newTitle, Priority newPriority, LocalDate newDeadline, boolean removeDeadline) {
        Task task = requireOwnedTask(taskId);
        task.requireEditable();
        TaskTitle title = newTitle == null ? task.getTitle() : new TaskTitle(newTitle);
        Priority priority = newPriority == null ? task.getPriority() : newPriority;
        Deadline deadline;
        if (removeDeadline) {
            deadline = null;
        } else if (newDeadline != null) {
            deadline = Deadline.of(newDeadline, LocalDate.now(clock));
        } else {
            deadline = task.getDeadline().orElse(null);
        }
        task.edit(title, priority, deadline);
        return task;
    }

    public Task changeStatus(long taskId, TaskStatus newStatus) {
        Task task = requireOwnedTask(taskId);
        task.changeStatus(newStatus);
        return task;
    }

    public void delete(long taskId) {
        requireOwnedTask(taskId);
        tasks.remove(taskId);
    }

    public List<Task> getOverdueTasks() {
        long userId = userService.requireUserId();
        LocalDate today = LocalDate.now(clock);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (lists.get(task.getListId()).isOwnedBy(userId) && task.isOverdue(today)) {
                result.add(task);
            }
        }
        result.sort(Comparator
                .comparing((Task task) -> task.getDeadline().orElseThrow().date())
                .thenComparing(Task::getId));
        return result;
    }

    public String getListName(long listId) {
        return requireOwnedList(listId).getName().value();
    }

    private TodoList requireOwnedList(long listId) {
        long userId = userService.requireUserId();
        TodoList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(userId)) {
            throw new DomainException("Item not found.");
        }
        return list;
    }

    private Task requireOwnedTask(long taskId) {
        long userId = userService.requireUserId();
        Task task = tasks.get(taskId);
        if (task == null || !lists.get(task.getListId()).isOwnedBy(userId)) {
            throw new DomainException("Item not found.");
        }
        return task;
    }
}
