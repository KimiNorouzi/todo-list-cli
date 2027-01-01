package com.todolist.service;

import com.todolist.model.Task;
import com.todolist.model.TodoList;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.TodoListRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Story 12: the overdue tasks of the signed-in user, gathered from all lists. */
public final class OverdueTaskService {

    private static final Comparator<OverdueTask> OLDEST_DEADLINE_FIRST = Comparator
            .comparing((OverdueTask row) -> row.task().getDeadline().orElseThrow().date())
            .thenComparing(row -> row.task().getId());

    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;
    private final Clock clock;

    public OverdueTaskService(TodoListRepository lists, TaskRepository tasks, CurrentUser currentUser, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public List<OverdueTask> getOverdueTasks() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwnerId(currentUser.requireId()).stream()
                .flatMap(list -> overdueIn(list, today))
                .sorted(OLDEST_DEADLINE_FIRST)
                .toList();
    }

    private Stream<OverdueTask> overdueIn(TodoList list, LocalDate today) {
        return tasks.findByListId(list.getId()).stream()
                .filter((Task task) -> task.isOverdue(today))
                .map(task -> new OverdueTask(task, list.getName()));
    }
}
