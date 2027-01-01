package com.todolist.cli;

import com.todolist.model.Deadline;
import com.todolist.model.DeadlineChange;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.service.OverdueTask;
import com.todolist.service.OverdueTaskService;
import com.todolist.service.TaskEdit;
import com.todolist.service.TaskService;

import java.util.List;

/** Screens of stories 7 to 12. */
public final class TaskCli {

    private static final List<Priority> PRIORITIES = List.of(Priority.values());
    private static final List<TaskStatus> STATUSES = List.of(TaskStatus.values());

    private final Console console;
    private final TaskService taskService;
    private final OverdueTaskService overdueTaskService;

    public TaskCli(Console console, TaskService taskService, OverdueTaskService overdueTaskService) {
        this.console = console;
        this.taskService = taskService;
        this.overdueTaskService = overdueTaskService;
    }

    void add() {
        long listId = console.askId("List id: ");
        String title = console.ask("Title: ");
        Priority priority = Console.parseChoice(console.ask("Priority (1-Low, 2-Medium, 3-High): "), PRIORITIES);
        String date = console.ask("Deadline (yyyy-MM-dd, empty for none): ");
        Task task = taskService.add(listId, title, priority, date.isBlank() ? null : Console.parseDate(date));
        console.println("Task #" + task.getId() + " added: " + task.getTitle());
    }

    void showList() {
        List<Task> tasks = taskService.getTasks(console.askId("List id: "));
        if (tasks.isEmpty()) {
            console.println("This list has no tasks.");
            return;
        }
        tasks.forEach(task -> console.println(format(task)));
    }

    void edit() {
        long taskId = console.askId("Task id: ");
        String title = console.ask("New title (empty = keep): ");
        String priority = console.ask("New priority (1-Low, 2-Medium, 3-High, empty = keep): ");
        String date = console.ask("New deadline (yyyy-MM-dd, '-' = remove, empty = keep): ");
        Task task = taskService.edit(taskId, new TaskEdit(
                title.isEmpty() ? null : title,
                priority.isBlank() ? null : Console.parseChoice(priority, PRIORITIES),
                parseDeadlineChange(date)));
        console.println("Task updated.");
        console.println(format(task));
    }

    void changeStatus() {
        long taskId = console.askId("Task id: ");
        TaskStatus status = Console.parseChoice(console.ask("New status (1-Pending, 2-Done): "), STATUSES);
        Task task = taskService.changeStatus(taskId, status);
        console.println("Task #" + task.getId() + " is now " + task.getStatus().label() + ".");
    }

    void delete() {
        Task task = taskService.getTask(console.askId("Task id: "));
        String answer = console.ask("Delete task #" + task.getId() + " \"" + task.getTitle() + "\"? (y/n): ");
        if (!isYes(answer)) {
            console.println("Deletion cancelled. The task is still in the list.");
            return;
        }
        taskService.delete(task.getId());
        console.println("Task #" + task.getId() + " deleted.");
    }

    void showOverdue() {
        List<OverdueTask> rows = overdueTaskService.getOverdueTasks();
        if (rows.isEmpty()) {
            console.println("You have no overdue tasks.");
            return;
        }
        rows.forEach(row -> console.println(format(row.task()) + " | list: " + row.listName()));
    }

    private static DeadlineChange parseDeadlineChange(String text) {
        if (text.isBlank()) {
            return DeadlineChange.keep();
        }
        return text.strip().equals("-") ? DeadlineChange.remove() : DeadlineChange.setTo(Console.parseDate(text));
    }

    private static boolean isYes(String answer) {
        String text = answer.strip();
        return text.equalsIgnoreCase("y") || text.equalsIgnoreCase("yes");
    }

    private static String format(Task task) {
        return "#" + task.getId() + " | " + task.getTitle() + " | priority: " + task.getPriority().label()
                + " | deadline: " + task.getDeadline().map(Deadline::toString).orElse("No deadline")
                + " | status: " + task.getStatus().label();
    }
}
