package com.todolist.cli;

import com.todolist.model.TodoList;
import com.todolist.service.ListSummary;
import com.todolist.service.TodoListService;

import java.util.List;

/** Screens of stories 4 to 6. */
public final class ListCli {

    private final Console console;
    private final TodoListService listService;

    public ListCli(Console console, TodoListService listService) {
        this.console = console;
        this.listService = listService;
    }

    void create() {
        TodoList list = listService.create(console.ask("List name: "));
        console.println("List #" + list.getId() + " created: " + list.getName());
    }

    void showAll() {
        List<ListSummary> summaries = listService.getSummaries();
        if (summaries.isEmpty()) {
            console.println("You have no lists yet.");
            return;
        }
        summaries.forEach(summary -> console.println("#" + summary.id() + " | " + summary.name()
                + " | remaining tasks: " + summary.pendingTasks()));
    }

    void delete() {
        long listId = console.askId("List id: ");
        listService.delete(listId);
        console.println("List #" + listId + " deleted.");
    }
}
