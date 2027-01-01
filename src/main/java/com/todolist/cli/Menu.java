package com.todolist.cli;

import java.util.List;

/** Shows its options and runs the chosen one. It does not know what any option does. */
final class Menu {

    private final Console console;
    private final List<MenuOption> options;

    Menu(Console console, List<MenuOption> options) {
        this.console = console;
        this.options = List.copyOf(options);
    }

    void show(String title) {
        console.println("");
        console.println("--- " + title + " ---");
        options.forEach(option -> console.println(option.key() + ") " + option.label()));
        String choice = console.ask("Choice: ");
        options.stream()
                .filter(option -> option.key().equals(choice))
                .findFirst()
                .orElseThrow(() -> new InputException("Unknown option."))
                .action()
                .run();
    }
}
