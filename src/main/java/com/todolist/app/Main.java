package com.todolist.app;

import com.todolist.cli.AccountCli;
import com.todolist.cli.Console;
import com.todolist.cli.ListCli;
import com.todolist.cli.TaskCli;
import com.todolist.cli.TodoCli;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.TodoListRepository;
import com.todolist.repository.UserRepository;
import com.todolist.repository.memory.InMemoryTaskRepository;
import com.todolist.repository.memory.InMemoryTodoListRepository;
import com.todolist.repository.memory.InMemoryUserRepository;
import com.todolist.security.Pbkdf2PasswordHasher;
import com.todolist.service.AuthService;
import com.todolist.service.OverdueTaskService;
import com.todolist.service.OwnershipGuard;
import com.todolist.service.Session;
import com.todolist.service.TaskService;
import com.todolist.service.TodoListService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/** The composition root: the only class that names the concrete implementations. */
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
        UserRepository users = new InMemoryUserRepository();
        TodoListRepository lists = new InMemoryTodoListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();

        Session session = new Session();
        OwnershipGuard guard = new OwnershipGuard(lists, tasks, session);
        AuthService authService = new AuthService(users, new Pbkdf2PasswordHasher(), session);
        TodoListService listService = new TodoListService(lists, tasks, session, guard);
        TaskService taskService = new TaskService(tasks, guard, clock);
        OverdueTaskService overdueTaskService = new OverdueTaskService(lists, tasks, session, clock);

        Console console = new Console(in, out);
        new TodoCli(console, authService,
                new AccountCli(console, authService),
                new ListCli(console, listService),
                new TaskCli(console, taskService, overdueTaskService)).start();
    }
}
