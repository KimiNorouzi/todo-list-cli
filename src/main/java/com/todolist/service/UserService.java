package com.todolist.service;

import com.todolist.model.DomainException;
import com.todolist.model.PasswordHash;
import com.todolist.model.RawPassword;
import com.todolist.model.User;
import com.todolist.model.Username;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Registration, login, logout and the signed-in user. */
public class UserService {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA512";
    private static final int ITERATIONS = 210_000;

    private final Map<Long, User> users;
    private long nextId = 1;
    private User currentUser;

    public UserService(Map<Long, User> users) {
        this.users = users;
    }

    public User register(String username, String password) {
        Username name = new Username(username);
        RawPassword rawPassword = new RawPassword(password);
        if (findByName(name) != null) {
            throw new DomainException("This username is already taken.");
        }
        User user = new User(nextId++, name, hash(rawPassword.value()));
        users.put(user.getId(), user);
        return user;
    }

    public User login(String username, String password) {
        User user = username == null || username.isBlank() ? null : findByName(new Username(username));
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new DomainException("Invalid username or password.");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public long requireUserId() {
        if (currentUser == null) {
            throw new DomainException("Please log in first.");
        }
        return currentUser.getId();
    }

    private User findByName(Username name) {
        for (User user : users.values()) {
            if (user.getUsername().equals(name)) {
                return user;
            }
        }
        return null;
    }

    private PasswordHash hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] key = derive(password, salt);
        Base64.Encoder base64 = Base64.getEncoder();
        return new PasswordHash(base64.encodeToString(salt) + ":" + base64.encodeToString(key));
    }

    private boolean matches(String password, PasswordHash stored) {
        String[] parts = stored.value().split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, derive(password, salt));
    }

    private byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
