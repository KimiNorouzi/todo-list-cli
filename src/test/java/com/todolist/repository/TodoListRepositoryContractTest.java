package com.todolist.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.todolist.model.ListName;
import com.todolist.model.TodoList;

import org.junit.Test;

import java.util.List;

/** The promises of {@link TodoListRepository}. Every implementation must pass the same tests. */
public abstract class TodoListRepositoryContractTest {

    protected abstract TodoListRepository createRepository();

    private final TodoListRepository repository = createRepository();

    @Test
    public void savedListCanBeReadBackAndDeletedOnce() {
        TodoList list = saved(1, "Work");
        assertEquals("Work", repository.findById(list.getId()).orElseThrow().getName().value());
        assertTrue(repository.deleteById(list.getId()));
        assertFalse(repository.deleteById(list.getId()));
        assertTrue(repository.findById(list.getId()).isEmpty());
    }

    @Test
    public void listsOfAnOwnerComeInIdOrderWithoutOtherOwners() {
        TodoList first = saved(1, "Work");
        saved(2, "Work");
        TodoList third = saved(1, "Home");
        assertEquals(List.of(first, third), repository.findByOwnerId(1));
        assertTrue(repository.findByOwnerId(404).isEmpty());
    }

    private TodoList saved(long ownerId, String name) {
        TodoList list = new TodoList(repository.nextId(), ownerId, new ListName(name));
        repository.save(list);
        return list;
    }
}
