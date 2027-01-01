package com.todolist.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

public class ModelTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Test
    public void textsAreStrippedAndMeasuredInCharacters() {
        assertEquals("Work", new ListName("  Work ").value());
        assertEquals(40, new ListName("ک".repeat(40)).value().length());
        assertThrows(DomainException.class, () -> new ListName("a".repeat(41)));
        new TaskTitle("😀".repeat(80)); // two Java chars each, still 80 characters
        assertThrows(DomainException.class, () -> new TaskTitle("   "));
        assertThrows(DomainException.class, () -> new TaskTitle("a".repeat(81)));
    }

    @Test
    public void valueObjectsAreEqualByValueAndEntitiesById() {
        assertEquals(new ListName("Work"), new ListName(" Work "));
        assertEquals(Deadline.of(TODAY, TODAY), Deadline.of(TODAY, TODAY.minusDays(1)));
        assertEquals(new TodoList(1, 1, new ListName("A")), new TodoList(1, 1, new ListName("B")));
        assertNotEquals(new TodoList(1, 1, new ListName("A")), new TodoList(2, 1, new ListName("A")));
    }

    @Test
    public void rawPasswordNeedsEightCharactersAndNeverPrintsItself() {
        assertThrows(DomainException.class, () -> new RawPassword("1234567"));
        assertFalse(new RawPassword("12345678").toString().contains("1"));
    }

    @Test
    public void deadlineMayBeTodayButNotYesterday() {
        Deadline.of(TODAY, TODAY);
        assertThrows(DomainException.class, () -> Deadline.of(TODAY.minusDays(1), TODAY));
    }

    @Test
    public void taskIsOverdueOnlyWhenPendingAndAfterItsDeadline() {
        Task task = task(Deadline.of(TODAY, TODAY));
        assertFalse(task.isOverdue(TODAY));
        assertTrue(task.isOverdue(TODAY.plusDays(1)));
        task.changeStatus(TaskStatus.DONE);
        assertFalse(task.isOverdue(TODAY.plusDays(1)));
        assertFalse(task(null).isOverdue(TODAY));
    }

    @Test
    public void currentStatusAndDoneTasksAreProtected() {
        Task task = task(null);
        assertThrows(DomainException.class, () -> task.changeStatus(TaskStatus.PENDING));
        task.changeStatus(TaskStatus.DONE);
        assertThrows(DomainException.class, () -> task.edit(new TaskTitle("New"), Priority.HIGH, null));
        assertEquals("Report", task.getTitle().value());
    }

    private static Task task(Deadline deadline) {
        return new Task(1, 1, new TaskTitle("Report"), Priority.LOW, deadline);
    }
}
