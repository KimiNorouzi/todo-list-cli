package com.todolist.app;

import com.todolist.cli.TodoCli;
import com.todolist.model.Task;
import com.todolist.model.TodoList;
import com.todolist.model.User;
import com.todolist.service.TaskService;
import com.todolist.service.TodoListService;
import com.todolist.service.UserService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

/** Starts the program: creates the in-memory data and connects the parts. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                Clock.systemDefaultZone());
    }

    /** Separate from main so that tests can supply the input, the output and the date. */
    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        Map<Long, User> users = new LinkedHashMap<>();
        Map<Long, TodoList> lists = new LinkedHashMap<>();
        Map<Long, Task> tasks = new LinkedHashMap<>();
        UserService userService = new UserService(users);
        TodoListService listService = new TodoListService(lists, tasks, userService);
        TaskService taskService = new TaskService(lists, tasks, userService, clock);
        new TodoCli(in, out, userService, listService, taskService).start();
    }
}
