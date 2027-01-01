package com.todolist.repository.memory;

import com.todolist.model.Task;
import com.todolist.repository.TaskRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps tasks in memory, ordered by id, and copies them on the way in and out. */
public final class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task.copy());
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id)).map(Task::copy);
    }

    @Override
    public List<Task> findByListId(long listId) {
        return tasks.values().stream().filter(task -> task.getListId() == listId).map(Task::copy).toList();
    }

    @Override
    public boolean deleteById(long id) {
        return tasks.remove(id) != null;
    }
}
