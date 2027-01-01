package com.todolist.cli;

/** The typed text does not have the expected shape, for example letters instead of a number. */
class InputException extends RuntimeException {

    InputException(String message) {
        super(message);
    }
}
