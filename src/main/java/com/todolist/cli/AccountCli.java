package com.todolist.cli;

import com.todolist.model.User;
import com.todolist.service.AuthService;

/** Screens of stories 1 to 3. */
public final class AccountCli {

    private final Console console;
    private final AuthService authService;

    public AccountCli(Console console, AuthService authService) {
        this.console = console;
        this.authService = authService;
    }

    void register() {
        String username = console.ask("Username: ");
        String password = console.ask("Password (at least 8 characters): ");
        User user = authService.register(username, password);
        console.println("Account created for " + user.getUsername() + ". You can log in now.");
    }

    void login() {
        String username = console.ask("Username: ");
        String password = console.ask("Password: ");
        User user = authService.login(username, password);
        console.println("Welcome, " + user.getUsername() + "!");
    }

    void logout() {
        authService.logout();
        console.println("You are logged out.");
    }
}
