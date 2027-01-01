package com.todolist.repository;

import com.todolist.repository.memory.InMemoryTaskRepository;

public class InMemoryTaskRepositoryTest extends TaskRepositoryContractTest {

    @Override
    protected TaskRepository createRepository() {
        return new InMemoryTaskRepository();
    }
}
