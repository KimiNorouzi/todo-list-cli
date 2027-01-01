package com.todolist.cli;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.todolist.model.User;
import com.todolist.model.Username;
import com.todolist.repository.DataAccessException;
import com.todolist.repository.UserRepository;
import com.todolist.security.Pbkdf2PasswordHasher;
import com.todolist.service.AuthService;
import com.todolist.service.Session;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** A failing storage must be shown as a system error and must not end the program. */
public class SystemErrorTest {

    @Test
    public void storageFailureIsShownAsASystemErrorAndTheMenuContinues() {
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        Console console = new Console(
                new BufferedReader(new StringReader("2\nkimia\npassword1\n0\n")),
                new PrintStream(screen, true, StandardCharsets.UTF_8));
        AuthService auth = new AuthService(new BrokenUserRepository(), new Pbkdf2PasswordHasher(), new Session());

        new TodoCli(console, auth, new AccountCli(console, auth),
                new ListCli(console, null), new TaskCli(console, null, null)).start();

        String text = screen.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("System error:"));
        assertFalse(text.contains("Invalid username or password."));
        assertTrue(text.endsWith("Goodbye!" + System.lineSeparator()));
    }

    private static final class BrokenUserRepository implements UserRepository {

        @Override
        public long nextId() {
            throw new DataAccessException("storage is unreachable", null);
        }

        @Override
        public void save(User user) {
            throw new DataAccessException("storage is unreachable", null);
        }

        @Override
        public Optional<User> findByUsername(Username username) {
            throw new DataAccessException("storage is unreachable", null);
        }
    }
}
