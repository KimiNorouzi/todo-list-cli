package com.todolist.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.model.TaskTitle;

import org.junit.Test;

import java.util.List;

/** The promises of {@link TaskRepository}. Every implementation must pass the same tests. */
public abstract class TaskRepositoryContractTest {

    protected abstract TaskRepository createRepository();

    private final TaskRepository repository = createRepository();

    @Test
    public void savedTaskCanBeReadBack() {
        Task task = saved(1);
        assertEquals("Report", repository.findById(task.getId()).orElseThrow().getTitle().value());
    }

    @Test
    public void missingDataGivesAnEmptyResultAndNotAnException() {
        assertTrue(repository.findById(404).isEmpty());
        assertTrue(repository.findByListId(404).isEmpty());
        assertFalse(repository.deleteById(404));
    }

    @Test
    public void idsAreNotReusedAfterDeletion() {
        Task first = saved(1);
        assertTrue(repository.deleteById(first.getId()));
        assertNotEquals(first.getId(), repository.nextId());
    }

    @Test
    public void tasksOfAListComeInIdOrderWithoutOtherLists() {
        Task first = saved(1);
        saved(2);
        Task third = saved(1);
        repository.save(first);
        assertEquals(List.of(first, third), repository.findByListId(1));
    }

    @Test
    public void changesAreVisibleOnlyAfterSave() {
        long id = saved(1).getId();
        Task copy = repository.findById(id).orElseThrow();
        copy.changeStatus(TaskStatus.DONE);
        assertTrue(repository.findById(id).orElseThrow().isPending());
        repository.save(copy);
        assertFalse(repository.findById(id).orElseThrow().isPending());
    }

    private Task saved(long listId) {
        Task task = new Task(repository.nextId(), listId, new TaskTitle("Report"), Priority.LOW, null);
        repository.save(task);
        return task;
    }
}
