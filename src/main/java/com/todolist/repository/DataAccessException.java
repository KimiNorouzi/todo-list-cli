package com.todolist.repository;

/**
 * The storage could not complete an operation. It says nothing about whether the requested data
 * exists; "not found" is reported by an empty result, never by this exception.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
