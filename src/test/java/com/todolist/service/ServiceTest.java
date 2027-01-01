package com.todolist.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.todolist.model.DeadlineChange;
import com.todolist.model.DomainException;
import com.todolist.model.PasswordHash;
import com.todolist.model.Priority;
import com.todolist.model.RawPassword;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.model.TodoList;
import com.todolist.model.Username;
import com.todolist.repository.DataAccessException;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.TodoListRepository;
import com.todolist.repository.UserRepository;
import com.todolist.repository.memory.InMemoryTaskRepository;
import com.todolist.repository.memory.InMemoryTodoListRepository;
import com.todolist.repository.memory.InMemoryUserRepository;
import com.todolist.security.Pbkdf2PasswordHasher;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/** Services tested without the terminal, with replaceable collaborators. */
public class ServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-10T08:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    private final UserRepository users = new InMemoryUserRepository();
    private final TodoListRepository lists = new InMemoryTodoListRepository();
    private final TaskRepository tasks = new InMemoryTaskRepository();
    private final Session session = new Session();
    private final OwnershipGuard guard = new OwnershipGuard(lists, tasks, session);
    private final AuthService auth = new AuthService(users, new FakeHasher(), session);
    private final TodoListService listService = new TodoListService(lists, tasks, session, guard);
    private final TaskService taskService = new TaskService(tasks, guard, CLOCK);
    private final OverdueTaskService overdue = new OverdueTaskService(lists, tasks, session, CLOCK);

    @Before
    public void signIn() {
        auth.register("kimia", "password1");
        auth.login("kimia", "password1");
    }

    @Test
    public void everyListAndTaskOperationNeedsALogin() {
        auth.logout();
        List<ThrowingRunnable> operations = List.of(
                () -> listService.create("Work"),
                () -> listService.getSummaries(),
                () -> listService.delete(1),
                () -> taskService.add(1, "Report", Priority.LOW, null),
                () -> taskService.getTasks(1),
                () -> taskService.getTask(1),
                () -> taskService.edit(1, new TaskEdit("New", null, DeadlineChange.keep())),
                () -> taskService.changeStatus(1, TaskStatus.DONE),
                () -> taskService.delete(1),
                () -> overdue.getOverdueTasks());
        operations.forEach(operation -> assertThrows(NotLoggedInException.class, operation));
    }

    @Test
    public void failedLoginLeavesTheVisitorAsGuest() {
        auth.logout();
        assertThrows(DomainException.class, () -> auth.login("kimia", "wrong-pass"));
        assertTrue(auth.currentUser().isEmpty());
    }

    @Test
    public void rejectedEditChangesNothingInTheStorage() {
        long listId = listService.create("Work").getId();
        long taskId = taskService.add(listId, "Report", Priority.LOW, TODAY).getId();
        TaskEdit edit = new TaskEdit("New title", Priority.HIGH, DeadlineChange.setTo(TODAY.minusDays(1)));
        assertThrows(DomainException.class, () -> taskService.edit(taskId, edit));
        Task stored = tasks.findById(taskId).orElseThrow();
        assertEquals("Report", stored.getTitle().value());
        assertEquals(Priority.LOW, stored.getPriority());
        assertEquals(TODAY, stored.getDeadline().orElseThrow().date());
    }

    @Test
    public void storageFailureIsNotReportedAsNotFound() {
        OwnershipGuard brokenGuard = new OwnershipGuard(new BrokenListRepository(), tasks, session);
        assertThrows(DataAccessException.class, () -> brokenGuard.requireList(1));
        assertThrows(NotFoundException.class, () -> guard.requireList(1));
    }

    @Test
    public void realHasherIsSaltedAndRecognisesThePassword() {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        PasswordHash first = hasher.hash(new RawPassword("password1"));
        assertTrue(hasher.matches("password1", first));
        assertFalse(hasher.matches("Password1", first));
        assertFalse(first.value().contains("password1"));
        assertNotEquals(first, hasher.hash(new RawPassword("password1")));
        assertTrue(users.findByUsername(new Username("kimia")).isPresent());
    }

    /** Fast replacement, possible because the service depends on the interface only. */
    private static final class FakeHasher implements PasswordHasher {

        @Override
        public PasswordHash hash(RawPassword password) {
            return new PasswordHash("fake:" + password.value().hashCode());
        }

        @Override
        public boolean matches(String typedPassword, PasswordHash hash) {
            return hash.value().equals("fake:" + typedPassword.hashCode());
        }
    }

    /** A storage that is always unreachable. */
    static final class BrokenListRepository implements TodoListRepository {

        private static DataAccessException failure() {
            return new DataAccessException("storage is unreachable", null);
        }

        @Override
        public long nextId() {
            throw failure();
        }

        @Override
        public void save(TodoList list) {
            throw failure();
        }

        @Override
        public Optional<TodoList> findById(long id) {
            throw failure();
        }

        @Override
        public List<TodoList> findByOwnerId(long ownerId) {
            throw failure();
        }

        @Override
        public boolean deleteById(long id) {
            throw failure();
        }
    }
}
