package com.todolist.service;

import com.todolist.model.DomainException;
import com.todolist.model.RawPassword;
import com.todolist.model.User;
import com.todolist.model.Username;
import com.todolist.repository.UserRepository;

import java.util.Optional;

/** Stories 1 to 3: registration, login and logout. */
public final class AuthService {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public User register(String username, String password) {
        Username name = new Username(username);
        RawPassword rawPassword = new RawPassword(password);
        if (users.findByUsername(name).isPresent()) {
            throw new DomainException("This username is already taken.");
        }
        User user = new User(users.nextId(), name, hasher.hash(rawPassword));
        users.save(user);
        return user;
    }

    /** The message is the same for a wrong name and a wrong password, so it does not reveal which names exist. */
    public User login(String username, String password) {
        User user = find(username)
                .filter(found -> hasher.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new DomainException("Invalid username or password."));
        session.open(user);
        return user;
    }

    public void logout() {
        session.close();
    }

    public Optional<User> currentUser() {
        return session.user();
    }

    private Optional<User> find(String username) {
        return username == null || username.isBlank()
                ? Optional.empty()
                : users.findByUsername(new Username(username));
    }
}
