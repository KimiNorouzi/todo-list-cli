package com.todolist.service;

import com.todolist.model.Deadline;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.model.TaskTitle;
import com.todolist.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Stories 7 to 11: adding, showing, editing, completing and deleting tasks. */
public final class TaskService {

    private final TaskRepository tasks;
    private final OwnershipGuard guard;
    private final Clock clock;

    public TaskService(TaskRepository tasks, OwnershipGuard guard, Clock clock) {
        this.tasks = tasks;
        this.guard = guard;
        this.clock = clock;
    }

    /** @param deadline the last day, or null for a task without a deadline */
    public Task add(long listId, String title, Priority priority, LocalDate deadline) {
        guard.requireList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Deadline taskDeadline = deadline == null ? null : Deadline.of(deadline, LocalDate.now(clock));
        Task task = new Task(tasks.nextId(), listId, taskTitle, priority, taskDeadline);
        tasks.save(task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        guard.requireList(listId);
        return tasks.findByListId(listId);
    }

    public Task getTask(long taskId) {
        return guard.requireTask(taskId);
    }

    /** All new values are built and checked first; the task changes only if every one of them is valid. */
    public Task edit(long taskId, TaskEdit edit) {
        Task task = guard.requireTask(taskId);
        task.requireEditable();
        TaskTitle title = edit.title() == null ? task.getTitle() : new TaskTitle(edit.title());
        Priority priority = edit.priority() == null ? task.getPriority() : edit.priority();
        Deadline deadline = edit.deadline().applyTo(task.getDeadline().orElse(null), LocalDate.now(clock));
        task.edit(title, priority, deadline);
        tasks.save(task);
        return task;
    }

    public Task changeStatus(long taskId, TaskStatus newStatus) {
        Task task = guard.requireTask(taskId);
        task.changeStatus(newStatus);
        tasks.save(task);
        return task;
    }

    public void delete(long taskId) {
        guard.requireTask(taskId);
        tasks.deleteById(taskId);
    }
}
