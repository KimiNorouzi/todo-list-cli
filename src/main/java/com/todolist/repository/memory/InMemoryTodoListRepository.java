package com.todolist.repository.memory;

import com.todolist.model.TodoList;
import com.todolist.repository.TodoListRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps lists in memory, ordered by id. */
public final class InMemoryTodoListRepository implements TodoListRepository {

    private final Map<Long, TodoList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(TodoList list) {
        lists.put(list.getId(), list);
    }

    @Override
    public Optional<TodoList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TodoList> findByOwnerId(long ownerId) {
        return lists.values().stream().filter(list -> list.isOwnedBy(ownerId)).toList();
    }

    @Override
    public boolean deleteById(long id) {
        return lists.remove(id) != null;
    }
}
