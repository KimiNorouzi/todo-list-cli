package com.todolist.cli;

/** One line of a menu and what happens when it is chosen. */
record MenuOption(String key, String label, Runnable action) {
}
