package com.todolist.cli;

import com.todolist.model.DomainException;
import com.todolist.model.User;
import com.todolist.service.AuthService;

import java.util.List;
import java.util.Optional;

/** The main loop: picks the guest or the user menu and reports rejected requests. */
public final class TodoCli {

    private final Console console;
    private final AuthService authService;
    private final Menu guestMenu;
    private final Menu userMenu;
    private boolean running = true;

    public TodoCli(Console console, AuthService authService, AccountCli account, ListCli lists, TaskCli tasks) {
        this.console = console;
        this.authService = authService;
        this.guestMenu = new Menu(console, List.of(
                new MenuOption("1", "Register", account::register),
                new MenuOption("2", "Log in", account::login),
                new MenuOption("0", "Exit", this::stop)));
        this.userMenu = new Menu(console, List.of(
                new MenuOption("1", "Create list", lists::create),
                new MenuOption("2", "Show lists", lists::showAll),
                new MenuOption("3", "Delete list", lists::delete),
                new MenuOption("4", "Add task", tasks::add),
                new MenuOption("5", "Show tasks of a list", tasks::showList),
                new MenuOption("6", "Edit task", tasks::edit),
                new MenuOption("7", "Change task status", tasks::changeStatus),
                new MenuOption("8", "Delete task", tasks::delete),
                new MenuOption("9", "Show overdue tasks", tasks::showOverdue),
                new MenuOption("10", "Log out", account::logout),
                new MenuOption("0", "Exit", this::stop)));
    }

    public void start() {
        console.println("=== To-Do List ===");
        while (running) {
            try {
                showMenu();
            } catch (DomainException | InputException e) {
                console.println("Error: " + e.getMessage());
            } catch (EndOfInputException e) {
                stop();
            } catch (RuntimeException e) { // e.g. the storage failed: not the same as "not found"
                console.println("System error: the operation could not be completed. Please try again.");
            }
        }
        console.println("Goodbye!");
    }

    private void showMenu() {
        Optional<User> user = authService.currentUser();
        if (user.isPresent()) {
            userMenu.show("Menu (" + user.get().getUsername() + ")");
        } else {
            guestMenu.show("Guest menu");
        }
    }

    private void stop() {
        running = false;
    }
}
