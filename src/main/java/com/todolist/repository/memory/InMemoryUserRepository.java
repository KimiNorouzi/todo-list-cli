package com.todolist.repository.memory;

import com.todolist.model.User;
import com.todolist.model.Username;
import com.todolist.repository.UserRepository;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps users in memory for as long as the program runs. */
public final class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(user -> user.getUsername().equals(username)).findFirst();
    }
}
