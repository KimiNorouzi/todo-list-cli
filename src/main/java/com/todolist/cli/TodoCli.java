package com.todolist.cli;

import com.todolist.model.DomainException;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.model.TodoList;
import com.todolist.service.TaskService;
import com.todolist.service.TodoListService;
import com.todolist.service.UserService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** The whole command-line interface: menus, reading input and printing results. */
public class TodoCli {

    private final BufferedReader in;
    private final PrintStream out;
    private final UserService userService;
    private final TodoListService listService;
    private final TaskService taskService;
    private boolean running = true;

    public TodoCli(BufferedReader in, PrintStream out, UserService userService,
                   TodoListService listService, TaskService taskService) {
        this.in = in;
        this.out = out;
        this.userService = userService;
        this.listService = listService;
        this.taskService = taskService;
    }

    public void start() {
        out.println("=== To-Do List ===");
        while (running) {
            try {
                if (userService.getCurrentUser() == null) {
                    guestMenu();
                } else {
                    userMenu();
                }
            } catch (DomainException e) {
                out.println("Error: " + e.getMessage());
            } catch (EndOfInput e) {
                running = false;
            }
        }
        out.println("Goodbye!");
    }

    private void guestMenu() {
        out.println();
        out.println("--- Guest menu ---");
        out.println("1) Register");
        out.println("2) Log in");
        out.println("0) Exit");
        String choice = ask("Choice: ");
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> running = false;
            default -> out.println("Error: Unknown option.");
        }
    }

    private void userMenu() {
        out.println();
        out.println("--- Menu (" + userService.getCurrentUser().getUsername() + ") ---");
        out.println("1) Create list");
        out.println("2) Show lists");
        out.println("3) Delete list");
        out.println("4) Add task");
        out.println("5) Show tasks of a list");
        out.println("6) Edit task");
        out.println("7) Change task status");
        out.println("8) Delete task");
        out.println("9) Show overdue tasks");
        out.println("10) Log out");
        out.println("0) Exit");
        String choice = ask("Choice: ");
        switch (choice) {
            case "1" -> createList();
            case "2" -> showLists();
            case "3" -> deleteList();
            case "4" -> addTask();
            case "5" -> showTasks();
            case "6" -> editTask();
            case "7" -> changeStatus();
            case "8" -> deleteTask();
            case "9" -> showOverdue();
            case "10" -> logout();
            case "0" -> running = false;
            default -> out.println("Error: Unknown option.");
        }
    }

    private void register() {
        String username = ask("Username: ");
        String password = ask("Password (at least 8 characters): ");
        out.println("Account created for " + userService.register(username, password).getUsername() + ". You can log in now.");
    }

    private void login() {
        String username = ask("Username: ");
        String password = ask("Password: ");
        out.println("Welcome, " + userService.login(username, password).getUsername() + "!");
    }

    private void logout() {
        userService.logout();
        out.println("You are logged out.");
    }

    private void createList() {
        TodoList list = listService.create(ask("List name: "));
        out.println("List #" + list.getId() + " created: " + list.getName());
    }

    private void showLists() {
        List<TodoList> lists = listService.getLists();
        if (lists.isEmpty()) {
            out.println("You have no lists yet.");
            return;
        }
        for (TodoList list : lists) {
            out.println("#" + list.getId() + " | " + list.getName()
                    + " | remaining tasks: " + listService.countPending(list.getId()));
        }
    }

    private void deleteList() {
        long listId = askId("List id: ");
        listService.delete(listId);
        out.println("List #" + listId + " deleted.");
    }

    private void addTask() {
        long listId = askId("List id: ");
        String title = ask("Title: ");
        Priority priority = parsePriority(ask("Priority (1-Low, 2-Medium, 3-High): "));
        String date = ask("Deadline (yyyy-MM-dd, empty for none): ");
        Task task = taskService.add(listId, title, priority, date.isBlank() ? null : parseDate(date));
        out.println("Task #" + task.getId() + " added: " + task.getTitle());
    }

    private void showTasks() {
        List<Task> tasks = taskService.getTasks(askId("List id: "));
        if (tasks.isEmpty()) {
            out.println("This list has no tasks.");
            return;
        }
        for (Task task : tasks) {
            out.println(format(task));
        }
    }

    private void editTask() {
        long taskId = askId("Task id: ");
        String title = ask("New title (empty = keep): ");
        String priority = ask("New priority (1-Low, 2-Medium, 3-High, empty = keep): ");
        String date = ask("New deadline (yyyy-MM-dd, '-' = remove, empty = keep): ");
        boolean remove = date.strip().equals("-");
        Task task = taskService.edit(taskId,
                title.isEmpty() ? null : title,
                priority.isBlank() ? null : parsePriority(priority),
                remove || date.isBlank() ? null : parseDate(date),
                remove);
        out.println("Task updated.");
        out.println(format(task));
    }

    private void changeStatus() {
        long taskId = askId("Task id: ");
        String choice = ask("New status (1-Pending, 2-Done): ").strip();
        TaskStatus status;
        if (choice.equals("1")) {
            status = TaskStatus.PENDING;
        } else if (choice.equals("2")) {
            status = TaskStatus.DONE;
        } else {
            throw new DomainException("Please choose one of the listed numbers.");
        }
        Task task = taskService.changeStatus(taskId, status);
        out.println("Task #" + task.getId() + " is now " + task.getStatus().label() + ".");
    }

    private void deleteTask() {
        Task task = taskService.getTask(askId("Task id: "));
        String answer = ask("Delete task #" + task.getId() + " \"" + task.getTitle() + "\"? (y/n): ").strip();
        if (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("yes")) {
            out.println("Deletion cancelled. The task is still in the list.");
            return;
        }
        taskService.delete(task.getId());
        out.println("Task #" + task.getId() + " deleted.");
    }

    private void showOverdue() {
        List<Task> tasks = taskService.getOverdueTasks();
        if (tasks.isEmpty()) {
            out.println("You have no overdue tasks.");
            return;
        }
        for (Task task : tasks) {
            out.println(format(task) + " | list: " + taskService.getListName(task.getListId()));
        }
    }

    private String format(Task task) {
        return "#" + task.getId() + " | " + task.getTitle() + " | priority: " + task.getPriority().label()
                + " | deadline: " + task.getDeadline().map(Object::toString).orElse("No deadline")
                + " | status: " + task.getStatus().label();
    }

    private Priority parsePriority(String text) {
        return switch (text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new DomainException("Please choose one of the listed numbers.");
        };
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new DomainException("Please enter a valid date as yyyy-MM-dd.");
        }
    }

    private long askId(String prompt) {
        try {
            return Long.parseLong(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new DomainException("Please enter a valid number.");
        }
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) { // end of input: leave quietly
                out.println();
                throw new EndOfInput();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class EndOfInput extends RuntimeException {
    }
}
