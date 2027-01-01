package com.todolist.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Reads from and writes to the terminal, and checks only the shape of what was typed. */
public final class Console {

    private final BufferedReader in;
    private final PrintStream out;

    public Console(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    void println(String text) {
        out.println(text);
    }

    String ask(String prompt) {
        out.print(prompt);
        out.flush();
        String line = readLine();
        if (line == null) {
            out.println();
            throw new EndOfInputException();
        }
        return line;
    }

    long askId(String prompt) {
        try {
            return Long.parseLong(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new InputException("Please enter a valid number.");
        }
    }

    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new InputException("Please enter a valid date as yyyy-MM-dd.");
        }
    }

    /** Turns "1", "2", ... into the matching element of the offered options. */
    static <T> T parseChoice(String text, List<T> options) {
        for (int i = 0; i < options.size(); i++) {
            if (text.strip().equals(String.valueOf(i + 1))) {
                return options.get(i);
            }
        }
        throw new InputException("Please choose one of the listed numbers.");
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
